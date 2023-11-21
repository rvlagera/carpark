package dev.themobileapps.cp3.dispenser.controller

import dev.themobileapps.cp3.core.dto.BarrierDto
import dev.themobileapps.cp3.core.dto.DispenserReportDto
import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.view.DispenserView
import jssc.SerialPort
import jssc.SerialPortList
import kotlinx.coroutines.*
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import java.nio.file.Files
import java.nio.file.Paths
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Controller
class DispenserController(
    private val properties: AppProperties,
    private val dispenserService: DispenserService,
    private val dispenserReportService: DispenserReportService,
    private val barrierService: BarrierService,
    private val snapshotService: RetailSnapshotService,
    private val utilityService: UtilityService
) {
    private lateinit var port: SerialPort
    private var dataReceived = ""
    private var lastReceived = LocalDateTime.now()
    private var processing = false

    suspend fun process(view: DispenserView) {
        println(Thread.currentThread().name)

        for (port in SerialPortList.getPortNames()) {
            println(port)
        }

        port = SerialPort(properties.serialPort.comPort)
        port.openPort()
        port.setParams(
            properties.serialPort.baudRate,
            properties.serialPort.dataBits,
            properties.serialPort.stopBits,
            when (properties.serialPort.parity.uppercase()) {
                "ODD" -> SerialPort.PARITY_ODD
                "EVEN" -> SerialPort.PARITY_EVEN
                "MARK" -> SerialPort.PARITY_MARK
                "SPACE" -> SerialPort.PARITY_SPACE
                else -> SerialPort.PARITY_NONE
            }
        )
        port.addEventListener() { event ->
            if (event.isRXCHAR) {
                // skip if processing
                if (processing) {
                    port.readString()
                } else {
                    println("Serial event...")
                    if (ChronoUnit.MILLIS.between(lastReceived, LocalDateTime.now()) <= properties.serialPortDelay + 100) {
                        dataReceived += port.readString()
                    } else {
                        dataReceived = ""
                    }
//                CoroutineScope(Dispatchers.Default).launch { waitAndRead() }
                    lastReceived = LocalDateTime.now()
                }
            }
        }

        val stopProcessFile = Paths.get("./stop-process.txt")
        CoroutineScope(Dispatchers.Default).launch { Files.deleteIfExists(stopProcessFile) }
        delay(1000)
        println("Waiting for Push Button event...")

        while(!Files.exists(stopProcessFile)) {
            if (dataReceived.length >= 3) {
                processing = true
                dataReceived = ""
                println("${LocalDateTime.now()} Button Pushed...")

                // create retail transaction record
                val transaction = saveEntry()
                if (transaction.id != null && transaction.cardUid != null) {
                    // compute qr code content
                    var qrCodeContent = "${transaction.cardUid!!}|${properties.terminal}|" +
                            utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
                    qrCodeContent += "|" + dispenserService.getQrValidationCode(
                        baseSeed = transaction.cardUid!!,
                        initial = 0x02,
                        content = qrCodeContent
                    ).takeLast(properties.validationCodeLen)

                    // print qr
                    dispenserReportService.printQrCode(properties.terminal,
                        DispenserReportDto(
                            transaction.id!!,
                            properties.templateFile,
                            qrCodeContent,
                            properties.printerPort
                        )
                    )

                    // play announcement
                    view.playAudio()

                    // snapshot
                    if (properties.takeSnapshot) {
                        println("Taking snapshot...")
                    }


                    // barrier open request
                    println("Opening barrier...")
                    barrierService.openBarrier(
                        BarrierDto(
                            relayRequestFolder = properties.relayRequestFolder,
                            relayNo = properties.relayNo,
                            relayActiveDuration = properties.relayActiveDuration
                        )
                    )
                }

                port.readString()
                delay(properties.processTimeout.toLong())
                processing = false
                println("Waiting for Push Button event...")

            } else {
                port.writeString("*")
                delay(properties.serialPortDelay.toLong())
            }

        }

    }

    private fun saveEntry(): RetailTransactionDto {
        val transactionReq = RetailTransactionDto().apply {
            payUponEntry = false
            timeOfEntry = LocalDateTime.now()
            // replace with id after saving
            cardUid = utilityService.formatDate(LocalDateTime.now(), "MM/dd HH:mm:ss")
            timeOfEntry = LocalDateTime.now()
            parkingDuration = 0
            status = (RetailTransactionStatus.Parked).toString()
            gracePeriod = false
            complimentary = false
            lostCard = false
            subtotal = BigDecimal.ZERO
            vatDiscount = BigDecimal.ZERO
            discount = BigDecimal.ZERO
            totalAmount = BigDecimal.ZERO
            transNo = 0
            reprintNo = 0
            vatSales = BigDecimal.ZERO
            vat = BigDecimal.ZERO
            vatExempt = BigDecimal.ZERO
            zeroRated = BigDecimal.ZERO
        }
        return dispenserService.saveEntry(properties.terminal, transactionReq)
    }

}