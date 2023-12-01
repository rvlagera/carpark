package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.ScanTicketView
import dev.themobileapps.cp3.pos.view.SnapshotView
import dev.themobileapps.cp3.pos.view.TestPosView
import jssc.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import javax.swing.JFrame
import javax.swing.JOptionPane
import javax.swing.JPanel

@Service
class ScanTicketController(
    private val properties: AppProperties,
    private val qrCodeService: QrCodeService,
    private val retailTransactionService: RetailTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
) {

    var processing = false
    val initialDispenser: Byte = 0x02
    var port: SerialPort? = null

    fun waitForScan(view: ScanTicketView, parentView: TestPosView) {
        parentView.transaction = null
        processing = false

        CoroutineScope(Dispatchers.IO).launch {
            println("Opening Serial Port ${properties.serialPort.comPort}...")
            port = SerialPort(properties.serialPort.comPort)
            port!!.openPort()
            port!!.setParams(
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
            var dataAvailable = false
            port!!.addEventListener() { event ->
                if (event.isRXCHAR) {
                    if (!processing) {
                        processing = true
                        dataAvailable = true
                    }
                }
            }

            while (true) {
                while (!dataAvailable) {
                    delay(properties.serialPortDelay.toLong())
                }

                processing = true
                delay(properties.serialPortDelay.toLong())
                val qrCodeData = port!!.readString().lines().first()

//            port.closePort()
//            println("Closing Serial Port...")

                // validate qr code
                if (qrCodeService.isValidQrCode(initialDispenser, qrCodeData)) {
                    // retrieve transaction record
                    val transactionId = qrCodeData.take(qrCodeData.indexOf("|")).toInt(16)
                    val transaction = retailTransactionService.getRetailTransaction(transactionId)
                    if (transaction != null) {
                        if (transaction.status == RetailTransactionStatus.Parked) {
                            // get parker type
                            val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                            if (parkerType != null) {
                                // compute amount due
                                val timeOfPayment = LocalDateTime.now()
                                val parkingFee =
                                    computationService.computeParkingFee(
                                        parkerType,
                                        transaction.timeOfEntry!!,
                                        timeOfPayment
                                    )
                                if (!parkingFee.gracePeriod) {
                                    // update record
                                    parentView.posInfo.transaction = transaction

                                    // go to next stage
                                    closeSerialPort()
                                    view.frame.isEnabled = false
                                    view.lblHeader.text = "Please wait, retrieving snapshot..."
                                    SnapshotView(parentView)
                                    parentView.frame.isEnabled = true
                                    view.frame.dispose()

                                } else {
                                    println("Within Grace Period of Parker Type ${parkerType.code}...")
                                    JOptionPane.showConfirmDialog(view.frame, "Within Grace Period, no charges yet.",
                                        "POS", JOptionPane.DEFAULT_OPTION)
                                }

                            } else {
                                println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                            }

                        } else {
                            println("Status of transaction (Card UID: ${transaction.cardUid}) is not Parked...")
                        }

                    } else {
                        println("RetailTransaction record (${transactionId}) not found...")
                    }

                } else {
                    println("Invalid QR Code...")
                }

                view.txtCardUid.text = ""
                processing = false
                dataAvailable = false
            }
        }
    }

    fun nextStage(view: ScanTicketView, parentView: TestPosView) {
        parentView.transaction = null
        processing = true

        CoroutineScope(Dispatchers.Default).launch {
            val transactionId = ("0".repeat(8) + view.txtCardUid.text).takeLast(8).toInt(16)
            val transaction = retailTransactionService.getRetailTransaction(transactionId)
            if (transaction != null) {
                if (transaction.status == RetailTransactionStatus.Parked) {
                    // get parker type
                    val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                    if (parkerType != null) {
                        // compute amount due
                        val timeOfPayment = LocalDateTime.now()
                        val parkingFee =
                            computationService.computeParkingFee(parkerType, transaction.timeOfEntry!!, timeOfPayment)
                        if (!parkingFee.gracePeriod) {
                            // update record
                            parentView.posInfo.transaction = transaction

                            // go to next stage
                            closeSerialPort()
                            view.frame.isEnabled = false
                            view.lblHeader.text = "Please wait, retrieving snapshot..."
                            SnapshotView(parentView)
                            parentView.frame.isEnabled = true
                            view.frame.dispose()

                        } else {
                            println("Within Grace Period of Parker Type ${parkerType.code}...")
                            JOptionPane.showConfirmDialog(view.frame, "Within Grace Period, no charges yet.",
                                "POS", JOptionPane.DEFAULT_OPTION)
                        }

                    } else {
                        println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                    }

                } else {
                    println("Status of transaction (Card UID: ${transaction.cardUid}) is not Parked...")
                }

            } else {
                println("RetailTransaction record (${transactionId}) not found...")
            }

            view.txtCardUid.text = ""
            processing = false
        }

    }

    fun closeSerialPort() {
        if (port != null) {
            println("Closing Serial Port ${properties.serialPort.comPort}...")
            port!!.closePort()
        }
    }

}