package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.enums.TerminalType
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.service.CustomerDisplayService
import dev.themobileapps.cp3.pos.view.*
import jssc.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service
import java.lang.NumberFormatException
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.swing.JOptionPane

@Service
class ScanTicketController(
    private val properties: AppProperties,
    private val qrCodeService: QrCodeService,
    private val retailTransactionService: RetailTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
    private val utilityService: UtilityService,
    private val posService: PosService,
    private val customerDisplayService: CustomerDisplayService,
    private val terminalService: TerminalService
) {

    var processing = false
    val initialDispenser: Byte = 0x02
    val initialPos: Byte = 0x03
    var port: SerialPort? = null

    fun waitForScan(view: ScanTicketView, parentView: ParentPosView) {
        customerDisplayService.displayWelcome()

        parentView.transaction = null
        processing = false

        CoroutineScope(Dispatchers.IO).launch {
            println("Opening Serial Port ${properties.scannerPort.comPort}...")
            port = SerialPort(properties.scannerPort.comPort)
            port!!.openPort()
            port!!.setParams(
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
                var qrCodeData = port!!.readString().lines().first()

                println("${utilityService.getNow()} QR code scanned...")
                println(qrCodeData)

//            port.closePort()
//            println("Closing Serial Port...")

                // validate dispenser qr code
                if (qrCodeService.isValidQrCode(initialDispenser, qrCodeData)) {
                    try {
                        processDispenserQrCode(view, parentView, qrCodeData)
                    } catch (e: RateComputationException) {
                        println("Cannot compute parking fee: ${e.message}")
                        JOptionPane.showConfirmDialog(view.frame,
                            "Cannot compute parking fee. Please check the rate configuration.",
                            "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                    }

                // valid pos qr code
                } else if (qrCodeData.startsWith(">>>")) {
                    // validate pos qr code
                    qrCodeData = qrCodeData.substring(3)
                    if (qrCodeService.isValidQrCode(initialPos, qrCodeData)) {
                        processPosQrCode(view, parentView, qrCodeData)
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

    fun nextStage(view: ScanTicketView, parentView: ParentPosView) {
        parentView.transaction = null
        processing = true

        CoroutineScope(Dispatchers.Default).launch {
            var transactionId = 0
            try {
                transactionId = ("0".repeat(8) + view.txtCardUid.text).takeLast(8).toInt(16)
            } catch (e: NumberFormatException) {
                // do nothing
            }
            var transaction = retailTransactionService.getRetailTransaction(transactionId)
            // try by plate no.
            if (transaction == null) {
                val plateNo = view.txtCardUid.text.replace("*", "")
                transaction = retailTransactionService.getRetailTransactionByPlateNoAndStatus(plateNo, RetailTransactionStatus.Parked)
            }
            if (transaction != null) {
                if (transaction.status == RetailTransactionStatus.Parked) {
                    // get parker type
                    val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                    if (parkerType != null) {
                        // compute amount due
                        val timeOfPayment = utilityService.getNow().withSecond(0).withNano(0)
                        val parkingFee =
                            computationService.computeParkingFee(parkerType, transaction.timeOfEntry!!, timeOfPayment)
                        val terminal = terminalService.getTerminal(properties.terminal)
                        if (!parkingFee.gracePeriod || terminal!!.terminalType == TerminalType.Exit) {
                            // update record
                            if (parkingFee.gracePeriod) {
                                transaction.gracePeriod = true
                            }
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
                            JOptionPane.showConfirmDialog(
                                view.frame, "Within Grace Period, no charges yet.",
                                "Scan Ticket", JOptionPane.DEFAULT_OPTION
                            )
                        }

                    } else {
                        println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                        JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                            "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                    }

                } else {
                    println("Status of transaction (Card UID: ${transaction.cardUid}) is not Parked...")
                    JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                        "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                }

            } else {
                println("RetailTransaction record (${transactionId}) not found...")
                JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                    "Scan Ticket", JOptionPane.DEFAULT_OPTION)
            }

            view.txtCardUid.text = ""
            processing = false
        }

    }

    fun cancelTransaction(view: ScanTicketView, parentView: ParentPosView) {
        closeSerialPort()
        parentView.posInfo.transaction = null
        parentView.posInfo.updateStatusIfCanceled = false
        parentView.frame.isEnabled = true
        view.frame.dispose()

        customerDisplayService.clearDisplay()
    }

    fun closeSerialPort() {
        if (port != null) {
            println("Closing Serial Port ${properties.scannerPort.comPort}...")
            port!!.closePort()
        }
    }

    private fun processDispenserQrCode(view: ScanTicketView, parentView: ParentPosView, qrCodeData: String) {
        // retrieve transaction record
        val transactionId = qrCodeData.take(qrCodeData.indexOf("|")).toInt(16)
        val transaction = retailTransactionService.getRetailTransaction(transactionId)
        if (transaction != null) {
            if (transaction.status == RetailTransactionStatus.Parked) {
                // get parker type
                val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                if (parkerType != null) {
                    // compute amount due
                    val timeOfPayment = utilityService.getNow().withSecond(0).withNano(0)
                    val parkingFee =
                        computationService.computeParkingFee(
                            parkerType,
                            transaction.timeOfEntry!!,
                            timeOfPayment
                        )
                    val terminal = terminalService.getTerminal(properties.terminal)
                    if (!parkingFee.gracePeriod || terminal!!.terminalType == TerminalType.Exit) {
                        // update record
                        if (parkingFee.gracePeriod) {
                            transaction.gracePeriod = true
                        }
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
                        JOptionPane.showConfirmDialog(
                            view.frame, "Within Grace Period, no charges yet.",
                            "Scan Ticket", JOptionPane.DEFAULT_OPTION
                        )
                    }

                } else {
                    println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                    JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                        "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                }

            } else {
                println("Status of transaction (Card UID: ${transaction.cardUid}) is not Parked...")
                JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                    "Scan Ticket", JOptionPane.DEFAULT_OPTION)
            }

        } else {
            println("RetailTransaction record (${transactionId}) not found...")
            JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                "Scan Ticket", JOptionPane.DEFAULT_OPTION)
        }

    }

    private fun processPosQrCode(view: ScanTicketView, parentView: ParentPosView, qrCodeData: String) {
        // retrieve transaction record
        val transactionId = qrCodeData.take(qrCodeData.indexOf("|")).toInt(16)
        val transaction = retailTransactionService.getRetailTransaction(transactionId)
        if (transaction != null) {
            if (transaction.status == RetailTransactionStatus.Paid) {
                if (properties.paymentGracePeriod < ChronoUnit.MINUTES.between(transaction.timeOfPayment,
                        utilityService.getNow().withSecond(0).withNano(0))) {
                    // exceeded grace period ask if new record will be created
                    val timeOfEntryDisplay = utilityService.formatDate(transaction.timeOfPayment!!,
                        "MM/dd/yyyy hh:mm a")
                    val confirm = JOptionPane.showConfirmDialog(view.frame,
                        "Create new transaction \n(restarting at $timeOfEntryDisplay)?",
                        "Exceeded Grace Period", JOptionPane.YES_NO_OPTION)
                    if (confirm == JOptionPane.YES_OPTION) {
                        parentView.transaction = null
                        processing = true

                        CoroutineScope(Dispatchers.Default).launch {
                            // create entry record
                            val timeOfEntry = transaction.timeOfPayment!!.withSecond(0).withNano(0)
                            val transactionReq = RetailTransactionDto().apply {
                                payUponEntry = false
                                this.timeOfEntry = timeOfEntry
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
                            val newTransaction = posService.saveEntry(properties.terminal, transactionReq)
                            if (newTransaction != null) {
                                if (newTransaction.status == RetailTransactionStatus.Parked) {
                                    // get parker type
                                    val parkerType = parkerTypeService.getParkerType(newTransaction.parkerType!!.id!!)
                                    if (parkerType != null) {
                                        // compute amount due
                                        val timeOfPayment = utilityService.getNow().withSecond(0).withNano(0)
                                        val parkingFee = try {
                                            computationService.computeParkingFee(parkerType, newTransaction.timeOfEntry!!, timeOfPayment)
                                        } catch (e: RateComputationException) {
                                            // fail closed: cancel the just-created entry so no orphan Parked row remains
                                            println("Cannot compute parking fee: ${e.message}")
                                            posService.cancelTransaction(properties.terminal, properties.user, newTransaction)
                                            JOptionPane.showConfirmDialog(view.frame,
                                                "Cannot compute parking fee. Please check the rate configuration.",
                                                "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                                            processing = false
                                            null
                                        }
                                        if (parkingFee != null && !parkingFee.gracePeriod) {
                                            // update new record
                                            newTransaction.plateNo = transaction.plateNo
                                            newTransaction.entryTerminal = transaction.entryTerminal
                                            newTransaction.lostTicket = transaction.lostTicket
                                            newTransaction.snapshot = transaction.snapshot
                                            newTransaction.previousTransaction = transaction
                                            newTransaction.discountType = transaction.discountType
                                            newTransaction.discountName = transaction.discountName
                                            newTransaction.customerName = transaction.customerName
                                            newTransaction.customerAddress = transaction.customerAddress
                                            newTransaction.customerTin = transaction.customerTin
                                            newTransaction.customerBusiness = transaction.customerBusiness
                                            newTransaction.paymentType = transaction.paymentType
                                            posService.updateTransaction(properties.terminal, properties.user, newTransaction)

                                            // update old record
//                                            transaction.status = RetailTransactionStatus.Exited
                                            transaction.notes =
                                                (if (transaction.notes.isNullOrBlank()) "" else "${transaction.notes}; ") +
                                                "Exceeded grace period, new Card UID ${newTransaction.cardUid}"
                                            posService.updateTransaction(properties.terminal, properties.user, transaction)

                                            parentView.posInfo.transaction = newTransaction
                                            parentView.posInfo.updateStatusIfCanceled = true

                                            // go to next stage
                                            closeSerialPort()
                                            view.frame.isEnabled = false
                                            PaymentView(parentView)
                                            parentView.frame.isEnabled = true
                                            view.frame.dispose()

                                        } else if (parkingFee != null) {
                                            println("Within Grace Period of Parker Type ${parkerType.code}...")
                                            JOptionPane.showConfirmDialog(
                                                view.frame, "Within Grace Period, no charges yet.",
                                                "POS", JOptionPane.DEFAULT_OPTION
                                            )
                                        }

                                    } else {
                                        println("ParkerType record (${newTransaction.parkerType!!.code!!}) not found...")
                                        JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                                            "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                                    }

                                } else {
                                    println("Status of transaction (Card UID: ${newTransaction.cardUid}) is not Parked...")
                                    JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                                        "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                                }

                            } else {
                                println("Cannot create a Lost Ticket RetailTransaction...")
                                JOptionPane.showConfirmDialog(view.frame, "Error processing ticket.",
                                    "Scan Ticket", JOptionPane.DEFAULT_OPTION)
                            }

                        }

                    }
                }
            }
        }
    }
}