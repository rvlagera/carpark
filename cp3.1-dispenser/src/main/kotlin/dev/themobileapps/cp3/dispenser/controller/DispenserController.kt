package dev.themobileapps.cp3.dispenser.controller

import dev.themobileapps.cp3.core.dto.*
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.enums.SnapshotType
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.view.DispenserView
import jssc.SerialPort
import kotlinx.coroutines.*
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import java.awt.Color
import java.math.BigDecimal
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Controller
class DispenserController(
    private val properties: AppProperties,
    private val posService: PosService,
    private val dispenserReportService: DispenserReportService,
    private val qrCodeService: QrCodeService,
    private val barrierService: BarrierService,
    private val snapshotService: SnapshotService,
    private val utilityService: UtilityService
) {
//    private lateinit var port: SerialPort
    private var dataReceived = ""
    private var lastReceived = utilityService.getNow()
    private var processing = false

    suspend fun process(view: DispenserView) {
        println(Thread.currentThread().name)

        println("Opening Serial Port ${properties.pushButtonPort.comPort}...")
        val port = SerialPort(properties.pushButtonPort.comPort)
        port.openPort()
        port.setParams(
            properties.pushButtonPort.baudRate,
            properties.pushButtonPort.dataBits,
            properties.pushButtonPort.stopBits,
            when (properties.pushButtonPort.parity.uppercase()) {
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
                    if (ChronoUnit.MILLIS.between(lastReceived, utilityService.getNow()) <= properties.serialPortDelay + 100) {
                        dataReceived += port.readString()
                    } else {
                        dataReceived = ""
                    }
//                CoroutineScope(Dispatchers.Default).launch { waitAndRead() }
                    lastReceived = utilityService.getNow()
                }
            }
        }

        val stopProcessFile = Paths.get("./stop-process.txt")
        CoroutineScope(Dispatchers.Default).launch { Files.deleteIfExists(stopProcessFile) }
        delay(1000)
        println("Waiting for push button event...")
        view.topLabel.text = "READY:  Push the button to enter!"
        view.topLabel.foreground = Color.GREEN

        while(!Files.exists(stopProcessFile)) {
            if (dataReceived.length >= 2) {
                processing = true
                dataReceived = ""
                println("${utilityService.getNow()} Button pushed...")
                view.topLabel.text = "WAIT:  Processing..."
                view.topLabel.foreground = Color.ORANGE

                // create retail transaction record
                val transaction = saveEntry()
                if (transaction != null) {
                    CoroutineScope(Dispatchers.Swing).launch {
                        // play announcement
                        view.playAudio()
                    }

                    // compute qr code content
                    var qrCodeContent = "${transaction.cardUid!!}|${properties.terminal}|" +
                            utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
                    qrCodeContent += "|" + qrCodeService.getQrValidationCode(
                        baseSeed = transaction.cardUid!!,
                        initial = 0x02,
                        content = qrCodeContent
                    ).takeLast(properties.validationCodeLen)

                    // print qr
                    println("Printing QR Code...")
                    dispenserReportService.printQrCode(properties.terminal,
                        DispenserReportDto(
                            transaction.id!!,
                            properties.templateFile,
                            qrCodeContent,
                            properties.printerPort
                        )
                    )

                    // snapshot
                    if (properties.takeSnapshot) {
                        println("Taking snapshot...")
                        snapshotService.takeSnapshotsAndSave(
                            SnapshotDto(
                                requestId = transaction.id!!,
                                snapshotType = SnapshotType.Entry,
                                curlCommand = properties.curlCommand,
                                snapshotImageFolder = properties.snapshotImageFolder,
                                ipCameraType1 = properties.ipCameraType1,
                                ipCameraAddress1 = properties.ipCameraAddress1,
                                ipCameraUsername1 = properties.ipCameraUsername1,
                                ipCameraPassword1 = properties.ipCameraPassword1,
                                dualCamera = properties.dualCamera,
                                ipCameraType2 = properties.ipCameraType2,
                                ipCameraAddress2 = properties.ipCameraAddress2,
                                ipCameraUsername2 = properties.ipCameraUsername2,
                                ipCameraPassword2 = properties.ipCameraPassword2
                            )
                        )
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
                view.topLabel.text = "READY:  Push the button to enter!"
                view.topLabel.foreground = Color.GREEN

            } else {
                port.writeString("*")
                delay(properties.serialPortDelay.toLong())
            }

        }

    }

    private fun saveEntry(): RetailTransaction? {
        val transactionReq = RetailTransactionDto().apply {
            payUponEntry = false
            timeOfEntry = utilityService.getNow().withSecond(0).withNano(0)
            // replace with id after saving
            cardUid = utilityService.formatDate(utilityService.getNow(), "MM/dd HH:mm:ss")
            parkingDuration = 0
            status = (RetailTransactionStatus.Parked).toString()
            gracePeriod = false
            complimentary = false
            lostTicket = false
            subtotal = BigDecimal.ZERO
            vatDiscount = BigDecimal.ZERO
            discount = BigDecimal.ZERO
            totalAmount = BigDecimal.ZERO
            amountTendered = BigDecimal.ZERO
            changeDue = BigDecimal.ZERO
            transNo = 0
            reprintNo = 0
            vatSales = BigDecimal.ZERO
            vat = BigDecimal.ZERO
            vatExempt = BigDecimal.ZERO
            zeroRated = BigDecimal.ZERO
        }

        return posService.saveEntry(properties.terminal, transactionReq)
    }

}