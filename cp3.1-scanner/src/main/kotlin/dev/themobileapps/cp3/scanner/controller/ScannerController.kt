package dev.themobileapps.cp3.scanner.controller

import dev.themobileapps.cp3.core.dto.BarrierDto
import dev.themobileapps.cp3.core.dto.SnapshotDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.enums.SnapshotType
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.scanner.config.AppProperties
import dev.themobileapps.cp3.scanner.view.ScannerView
import jssc.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import java.awt.Color
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Controller
class ScannerController(
    private val properties: AppProperties,
    private val qrCodeService: QrCodeService,
    private val retailTransactionService: RetailTransactionService,
    private val terminalService: TerminalService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
    private val barrierService: BarrierService,
    private val snapshotService: SnapshotService,
    private val utilityService: UtilityService
) {

    val initialDispenser: Byte = 0x02
    val initialPos: Byte = 0x03

    suspend fun process(view: ScannerView) {
        println(Thread.currentThread().name)

        println("Opening Serial Port ${properties.scannerPort.comPort}...")
        val port = SerialPort(properties.scannerPort.comPort)
        port.openPort()
        port.setParams(
            properties.scannerPort.baudRate,
            properties.scannerPort.dataBits,
            properties.scannerPort.stopBits,
            when (properties.scannerPort.parity.uppercase()) {
                "ODD" -> SerialPort.PARITY_ODD
                "EVEN" -> SerialPort.PARITY_EVEN
                "MARK" -> SerialPort.PARITY_MARK
                "SPACE" -> SerialPort.PARITY_SPACE
                else -> SerialPort.PARITY_NONE
            }
        )
        var processing = false
        var insertProcessDelay = false
        var dataAvailable = false
        port.addEventListener() { event ->
            if (event.isRXCHAR) {
                if (!processing) {
                    dataAvailable = true
                }
            }
        }

        val stopProcessFile = Paths.get("./stop-process.txt")
        CoroutineScope(Dispatchers.Default).launch { Files.deleteIfExists(stopProcessFile) }
        delay(1000)
        println("Waiting for QR code scan event...")
        view.topLabel.text = "READY:  Scan the QR Code in your receipt!"
        view.topLabel.foreground = Color.GREEN

        while(!Files.exists(stopProcessFile)) {
            while (!dataAvailable) {
                delay(300)
            }
            processing = true
            insertProcessDelay = false
            delay(properties.serialPortDelay.toLong())
            var qrCodeData = port.readString().lines().first()

            println("${utilityService.getNow()} QR code scanned...")
            println(qrCodeData)
            view.topLabel.text = "WAIT:  Processing..."
            view.topLabel.foreground = Color.ORANGE

            // pos qr code
            if (qrCodeData.startsWith(">>>")) {
                // validate pos qr code
                qrCodeData = qrCodeData.substring(3)
                if (qrCodeService.isValidQrCode(initialPos, qrCodeData)) {
                    // retrieve transaction record
                    val transactionId = qrCodeData.take(qrCodeData.indexOf("|")).toInt(16)
                    val transaction = retailTransactionService.getRetailTransaction(transactionId)
                    if (transaction != null) {
                        if (transaction.status == RetailTransactionStatus.Paid ||
                            transaction.status == RetailTransactionStatus.Complimentary) {
                            val terminal = terminalService.getTerminal(properties.terminal)
                            if (terminal != null) {
                                // get parker type
                                val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                                if (parkerType != null) {
                                    // compute amount due
                                    val timeOfExit = utilityService.getNow().withSecond(0).withNano(0)
                                    val timeOfPayment = transaction.timeOfPayment
                                    if (properties.paymentGracePeriod >= ChronoUnit.MINUTES.between(timeOfPayment, timeOfExit)) {
                                        CoroutineScope(Dispatchers.Swing).launch {
                                            // play announcement
                                            view.playAudio1()
                                        }

                                        // update record
                                        transaction.timeOfExit = timeOfExit
                                        transaction.status = RetailTransactionStatus.Exited
                                        transaction.exitTerminal = terminal
                                        val updatedTransaction = retailTransactionService.save(transaction)

                                        takeSnapshotAndOpenBarrier(updatedTransaction)

                                        insertProcessDelay = true

                                    } else {
                                        CoroutineScope(Dispatchers.Swing).launch {
                                            // play announcement
                                            view.playAudio2()
                                        }
                                        println("Exceeded Payment Grace Period (${properties.paymentGracePeriod} min. <" +
                                                "${ChronoUnit.MINUTES.between(timeOfPayment, timeOfExit)})...")
                                    }
                                } else {
                                    println("ParkerType record (Card UID: ${transaction.parkerType!!.code}) not found...")
                                }

                            } else {
                                println("Terminal record (${properties.terminal}) not found...")
                            }

                        } else {
                            println("Status of transaction (Card UID: ${transaction.cardUid}) is not Paid...")
                        }

                    } else {
                        println("RetailTransaction record (${transactionId}) not found...")
                    }
                }

            // dispenser qr code
            } else {
                // validate dispenser qr code
                if (qrCodeService.isValidQrCode(initialDispenser, qrCodeData)) {
                    // retrieve transaction record
                    val transactionId = qrCodeData.take(qrCodeData.indexOf("|")).toInt(16)
                    val transaction = retailTransactionService.getRetailTransaction(transactionId)
                    if (transaction != null) {
                        if (transaction.status == RetailTransactionStatus.Parked) {
                            val terminal = terminalService.getTerminal(properties.terminal)
                            if (terminal != null) {
                                // get parker type
                                val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                                if (parkerType != null) {
                                    // compute amount due
                                    val timeOfExit = utilityService.getNow().withSecond(0).withNano(0)
                                    val parkingFee = try {
                                        computationService.computeParkingFee(
                                            parkerType,
                                            transaction.timeOfEntry!!,
                                            timeOfExit
                                        )
                                    } catch (e: RateComputationException) {
                                        // fail closed: deny exit but keep the gate loop alive
                                        println("Cannot compute parking fee: ${e.message}")
                                        null
                                    }
                                    if (parkingFee != null && parkingFee.gracePeriod) {
                                        CoroutineScope(Dispatchers.Swing).launch {
                                            // play announcement
                                            view.playAudio1()
                                        }

                                        // update record
                                        transaction.gracePeriod = true
                                        transaction.timeOfExit = timeOfExit
                                        transaction.status = RetailTransactionStatus.Exited
                                        transaction.exitTerminal = terminal
                                        val updatedTransaction = retailTransactionService.save(transaction)

                                        takeSnapshotAndOpenBarrier(updatedTransaction)

                                        insertProcessDelay = true

                                    } else {
                                        CoroutineScope(Dispatchers.Swing).launch {
                                            // play announcement
                                            view.playAudio2()
                                        }
                                        println("Exceeds Grace Period of Parker Type ${parkerType.code}...")
                                    }

                                } else {
                                    println("ParkerType record (${transaction.parkerType!!.code}) not found...")
                                }

                            } else {
                                println("Terminal record (${properties.terminal}) not found...")
                            }

                        } else {
                            println("Status of transaction (Card UID: ${transaction.cardUid}) is not Parked...")
                        }

                    } else {
                        println("RetailTransaction record (${transactionId}) not found...")
                    }
                }
            }

            if (insertProcessDelay) {
                delay(properties.processTimeout.toLong())
            }
            println("Waiting for QR code scan event...")
            view.topLabel.text = "READY:  Scan the QR Code in your receipt!"
            view.topLabel.foreground = Color.GREEN
            processing = false
            dataAvailable = false
        }

    }

    private fun takeSnapshotAndOpenBarrier(transaction: RetailTransaction) {
        // snapshot
        if (properties.takeSnapshot) {
            CoroutineScope(Dispatchers.IO).launch {
                println("Taking snapshot...")
                snapshotService.takeSnapshotsAndSave(
                    SnapshotDto(
                        requestId = transaction.id!!,
                        snapshotType = SnapshotType.Exit,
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
        }

        // barrier open request
        CoroutineScope(Dispatchers.IO).launch {
            println("Opening barrier...")
            barrierService.openBarrier(
                BarrierDto(
                    relayRequestFolder = properties.relayRequestFolder,
                    relayNo = properties.relayNo,
                    relayActiveDuration = properties.relayActiveDuration
                )
            )
        }
    }
}