package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.BarrierDto
import dev.themobileapps.cp3.core.dto.PosReportDto
import dev.themobileapps.cp3.core.dto.SnapshotDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.enums.SnapshotType
import dev.themobileapps.cp3.core.enums.TerminalType
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.pos.component.ProcessingStateComponent
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.dto.CustomerInfoDto
import dev.themobileapps.cp3.pos.dto.DiscountInfoDto
import dev.themobileapps.cp3.pos.dto.ParkerTypeDto
import dev.themobileapps.cp3.pos.dto.PaymentTypeDto
import dev.themobileapps.cp3.pos.service.CustomerDisplayService
import dev.themobileapps.cp3.pos.service.FeatureService
import dev.themobileapps.cp3.pos.view.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import java.awt.Dialog
import java.lang.NumberFormatException
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import javax.swing.JOptionPane

@Controller
class PaymentController(
    private val properties: AppProperties,
    private val parkerTypeService: ParkerTypeService,
    private val discountTypeService: DiscountTypeService,
    private val paymentTypeService: PaymentTypeService,
    private val computationService: ComputationService,
    private val userAccessService: UserAccessService,
    private val posService: PosService,
    private val posReportService: PosReportService,
    private val qrCodeService: QrCodeService,
    private val utilityService: UtilityService,
    private val customerDisplayService: CustomerDisplayService,
    private val processingState: ProcessingStateComponent,
    private val featureService: FeatureService,
    private val terminalService: TerminalService,
    private val snapshotService: SnapshotService,
    private val barrierService: BarrierService
) {

    val initialPos: Byte = 0x03

    fun computeParkingFee(view: PaymentView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction

        if (transaction != null) {
            // get parker type
            val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
            if (parkerType != null) {
                // compute amount due
                val timeOfPayment = utilityService.getNow().withSecond(0).withNano(0)
                val parkingFee =
                    try {
                        computationService.computeParkingFee(
                            parkerType,
                            transaction.timeOfEntry!!,
                            timeOfPayment
                        )
                    } catch (e: RateComputationException) {
                        println("Cannot compute parking fee: ${e.message}")
                        JOptionPane.showConfirmDialog(view.frame, "Cannot compute parking fee. Please check the rate configuration.",
                            "Payment", JOptionPane.DEFAULT_OPTION)
                        return
                    }
                if (!parkingFee.gracePeriod) {
                    // compute parameter
                    if (!transaction.computeParameter.isNullOrBlank()) {
                        val match = Regex(pattern = "^(\\w+)\\s+(\\d+\\.?\\d+)").find(transaction.computeParameter!!)
                        if (match != null) {
                            val keyword = match.groupValues[1]
                            val param = match.groupValues[2]

                            if (keyword.lowercase() == "add") {
                                var value = BigDecimal.ZERO
                                try {
                                    value = param.toBigDecimal()
                                    parkingFee.amount += value
                                } catch (e: NumberFormatException) {
                                    // do nothing
                                }
                            } else if (keyword.lowercase() == "fix") {
                                var value = BigDecimal.ZERO
                                try {
                                    value = param.toBigDecimal()
                                    parkingFee.amount = value
                                } catch (e: NumberFormatException) {
                                    // do nothing
                                }
                            }
                        }
                    }

                    // update record
                    transaction.timeOfPayment = timeOfPayment
                    transaction.subtotal= parkingFee.amount
                    transaction.parkingDuration = parkingFee.actualDuration
                    if (transaction.lostTicket!!) {
                        transaction.subtotal = transaction.subtotal!! + parkerType.lostTicketFee!!
                    }

                    // compute vat
                    val vatDivisor = (BigDecimal(100) + properties.vatRate)
                        .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
                    transaction.vatDiscount = BigDecimal.ZERO
                    transaction.discount = BigDecimal.ZERO
                    transaction.totalAmount = (transaction.subtotal!!
                        - transaction.vatDiscount!! - transaction.discount!!).setScale(2, RoundingMode.HALF_UP)
                    transaction.vatSales = transaction.totalAmount!!.divide(vatDivisor, 2, RoundingMode.HALF_UP)
                    transaction.vat = (transaction.totalAmount!! - transaction.vatSales!!)
                        .setScale(2, RoundingMode.HALF_UP)
                    transaction.vatExempt = BigDecimal.ZERO
                    transaction.zeroRated = BigDecimal.ZERO

                    // compute discount
                    val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
                    if (discountType != null) {
                        if (discountType.withoutVat!!) {
                            val salesLessVat = transaction.totalAmount!!.divide(vatDivisor, 2, RoundingMode.HALF_UP)
                            transaction.vatDiscount = (transaction.subtotal!! - salesLessVat).setScale(2, RoundingMode.HALF_UP)
                            transaction.vatSales = BigDecimal.ZERO
                            transaction.vat = BigDecimal.ZERO
                        }
                        val discountMultiplier = discountType.discountPercent!!
                            .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
                        transaction.discount = (transaction.subtotal!! - transaction.vatDiscount!!)
                            .multiply(discountMultiplier)
                        transaction.discount = transaction.discount!!.setScale(2, RoundingMode.HALF_UP)
                        transaction.totalAmount = (transaction.subtotal!!
                            - transaction.vatDiscount!! - transaction.discount!!).setScale(2, RoundingMode.HALF_UP)
                        if (transaction.vatDiscount!! > BigDecimal.ZERO) {
                            transaction.vatExempt = (transaction.subtotal!! - transaction.vatDiscount!!)
                                .setScale(2, RoundingMode.HALF_UP)
                        }
                    }

                } else {
                    val terminal = terminalService.getTerminal(properties.terminal)
                    if (terminal!!.terminalType == TerminalType.Exit) {
                        transaction.gracePeriod = true

                    } else {
                        println("Within Grace Period of Parker Type ${parkerType.code}...")
                        JOptionPane.showConfirmDialog(
                            view.frame, "Within Grace Period, no charges yet.",
                            "Payment", JOptionPane.DEFAULT_OPTION
                        )
                    }
                }
            } else {
                println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                JOptionPane.showConfirmDialog(view.frame, "Error processing payment computation.",
                    "Payment", JOptionPane.DEFAULT_OPTION)
            }
        } else {
            println("RetailTransaction record not found...")
            JOptionPane.showConfirmDialog(view.frame, "Error processing payment computation.",
                "Payment", JOptionPane.DEFAULT_OPTION)
        }

    }

    fun clearDisplay(view: PaymentView) {
        view.txtTimeOfEntry.text = ""
        view.txtParkingDuration.text = ""
        view.txtPlateNo.text = ""
        view.txtParkerType.text = ""
        view.txtComplimentary.text = ""
        view.txtLostTicket.text = ""
        view.txtDiscountInfo.text = ""
        view.txtCustomerInfo.text = ""
        view.txtTotalAmount.value = 0.0
        view.txtAmountTendered.value = 0.0
        view.txtChangeDue.value = 0.0
    }

    fun updateDisplay(view: PaymentView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction ?: return

        view.txtTimeOfEntry.text = utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy hh:mm a")
        view.txtParkingDuration.text = utilityService.formatDuration(transaction.parkingDuration)
        if (view.txtPlateNo.text.isBlank()) {
            view.txtPlateNo.text = transaction.plateNo
        }
        view.txtParkerType.text = (parkerTypeService.getParkerType(transaction.parkerType!!.id!!)!!.code ?: "") +
                (if (transaction.computeParameter.isNullOrBlank()) "" else " / ${transaction.computeParameter}")
        view.txtComplimentary.text = if (transaction.complimentary!!) "Yes" else "No"
        view.txtLostTicket.text = (if (transaction.lostTicket!!) "Yes" else "No") + " / " +
                (if (transaction.notes == null) "<Notes>" else transaction.notes)
        view.txtDiscountInfo.text = getDiscountInfo(transaction)
        view.txtCustomerInfo.text = getCustomerInfo(transaction)
        view.txtPaymentTypeInfo.text = getPaymentTypeInfo(transaction)
        view.txtTotalAmount.value = transaction.totalAmount
        recomputeChangeDue(view, parentView)

        customerDisplayService.updateDisplay("Total Amount:",
            (" ".repeat(properties.customerDisplaySize) + DecimalFormat("##,##0.00")
                .format(transaction.totalAmount)).takeLast(properties.customerDisplaySize))
    }

    fun getDiscountInfo(transaction: RetailTransaction): String {
        var result = ""
        val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
        if (discountType != null) {
            if (discountType.code == properties.noDiscount) {
                result = "${discountType.description}"
            } else {
                result = "${discountType.description} / ${transaction.discountName ?: "<Name>"}" +
                        " / ${transaction.discountNo ?: "<Discount No.>"}"
            }
        }

        return result
    }

    fun getCustomerInfo(transaction: RetailTransaction): String {
        return "${transaction.customerName ?: "<Name>"} / ${transaction.customerAddress ?: "<Address>"}" +
                " / ${transaction.customerTin ?: "<TIN>"} / ${transaction.customerBusiness ?: "<Business Style>"}"
    }

    fun getPaymentTypeInfo(transaction: RetailTransaction): String {
        var result = ""
        val paymentType = paymentTypeService.getPaymentType(transaction.paymentType!!.id!!)
        if (paymentType != null) {
            result = "${paymentType.description} / ${transaction.paymentRefNo ?: "<Ref No.>"}"
        }

        return result
    }

    fun recomputeChangeDue(view: PaymentView, parentView: ParentPosView) {
        var changeDue = BigDecimal.ZERO
        if (BigDecimal(view.txtAmountTendered.value.toString()) > BigDecimal.ZERO) {
            changeDue = BigDecimal(view.txtAmountTendered.value.toString()) -
                    BigDecimal(view.txtTotalAmount.value.toString())
            view.txtChangeDue.value = changeDue
        }
        val transaction = parentView.posInfo.transaction
        if (transaction != null) {
            transaction.amountTendered = BigDecimal(view.txtAmountTendered.value.toString())
            transaction.changeDue = changeDue
        }
    }

    fun updatePlateNo(view : PaymentView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction
        if (transaction != null) {
            transaction.plateNo = view.txtPlateNo.text
        }

    }

    fun btnHelpAction(view: PaymentView) {
        val message = """
            F1 - Help
            F2 - Car
            F3 - Motorcycle
            F4 - Delivery
            F5 - Parker Type
            F6 - Complimentary
            F7 - Toggle Lost Ticket
            F8 - Update Discount Info
            F9 - Update Customer Info
            F10 - Update Notes
            F11 - Payment Type
        """.trimIndent()
        JOptionPane.showConfirmDialog(view.frame, message,
            "Payment", JOptionPane.DEFAULT_OPTION)
    }

    fun btnCarAction(view: PaymentView, parentView: ParentPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            val transaction = parentView.posInfo.transaction
            val parkerType = parkerTypeService.getParkerType("CAR")
            if (parkerType != null && parentView.posInfo.transaction != null) {
                transaction!!.parkerType = parkerType
                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            } else {
                JOptionPane.showConfirmDialog(view.frame, "Error processing action.",
                    "Payment", JOptionPane.DEFAULT_OPTION)
            }
        }
    }

    fun btnMotorcycleAction(view: PaymentView, parentView: ParentPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            val transaction = parentView.posInfo.transaction
            val parkerType = parkerTypeService.getParkerType("MOTORCYCLE")
            if (parkerType != null && parentView.posInfo.transaction != null) {
                transaction!!.parkerType = parkerType
                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            } else {
                JOptionPane.showConfirmDialog(view.frame, "Error processing action.",
                    "Payment", JOptionPane.DEFAULT_OPTION)
            }
        }
    }

    fun btnDeliveryAction(view: PaymentView, parentView: ParentPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            val transaction = parentView.posInfo.transaction
            val parkerType = parkerTypeService.getParkerType("DELIVERY")
            if (parkerType != null && parentView.posInfo.transaction != null) {
                transaction!!.parkerType = parkerType
                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            } else {
                JOptionPane.showConfirmDialog(view.frame, "Error processing action.",
                    "Payment", JOptionPane.DEFAULT_OPTION)
            }
        }
    }

    fun btnParkerTypeAction(view: PaymentView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction
        var parkerType = parkerTypeService.getParkerType(transaction!!.parkerType!!.id!!)
        if (parkerType != null) {
            val parkerTypeView = ParkerTypeView(
                view.frame, "${properties.appTitle} - Open Cashier Shift",
                ParkerTypeDto(
                    parkerType = parkerType.code ?: "",
                    parameter = transaction.computeParameter ?: ""
                )
            )
            parkerTypeView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
            val result = parkerTypeView.showDialog()
            if (result.proceed) {
                parkerType = parkerTypeService.getParkerType(result.parkerType)
                if (parkerType != null) {
                    transaction.parkerType = parkerType
                    transaction.computeParameter = result.parameter.ifBlank { null }
                }

                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            }
        } else {
            JOptionPane.showConfirmDialog(view.frame, "Error processing action.",
                "Payment", JOptionPane.DEFAULT_OPTION)
        }

    }

    fun btnComplimentaryAction(view: PaymentView, parentView: ParentPosView) {
        if (processingState.processingInProgress.compareAndSet(false, true)) {
            val complimentaryView = ComplimentaryView(view.frame, "${properties.appTitle} - Complimentary")
            complimentaryView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
            val result = complimentaryView.showDialog()
            if (result.proceed) {
                val transaction = parentView.posInfo.transaction
                if (result.complimentaryNo.isNotBlank()) {
                    // confirm
                    val confirm = JOptionPane.showConfirmDialog(
                        view.frame,
                        """
                        Complimentary No.:  ${result.complimentaryNo}
                        
                        Choosing YES will make this a zero charge
                        transaction and print a complimentary ticket.
                        
                        Complimentary parking?
                    """.trimIndent(),
                        "Complimentary", JOptionPane.YES_NO_OPTION
                    )
                    if (confirm == JOptionPane.YES_OPTION) {
                        val cashier = userAccessService.getUserAccess(properties.user)
                        val discountType = discountTypeService.getDiscountType(properties.noDiscount)
                        val paymentType = paymentTypeService.getPaymentType(properties.cashPayment)

                        transaction!!.complimentary = true
                        transaction.complimentaryNo = result.complimentaryNo
                        transaction.lostTicket = false
                        transaction.discountType = discountType
                        transaction.subtotal = BigDecimal.ZERO
                        transaction.vatDiscount = BigDecimal.ZERO
                        transaction.discount = BigDecimal.ZERO
                        transaction.totalAmount = BigDecimal.ZERO
                        transaction.amountTendered = BigDecimal.ZERO
                        transaction.changeDue = BigDecimal.ZERO
                        transaction.vatSales = BigDecimal.ZERO
                        transaction.vat = BigDecimal.ZERO
                        transaction.vatExempt = BigDecimal.ZERO
                        transaction.zeroRated = BigDecimal.ZERO

                        transaction.status = RetailTransactionStatus.Paid
                        transaction.timeOfPayment = utilityService.getNow().withSecond(0).withNano(0)
                        transaction.cashier = cashier
                        transaction.paymentType = paymentType
                        posService.updatePayment(properties.terminal, properties.user, transaction)

                        posService.updatePreviousTransaction(properties.terminal, properties.user, transaction)

                        // print receipt
                        // compute qr code content
                        var qrCodeContent = "${transaction.cardUid!!}|${properties.terminal}|" +
                                utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
                        qrCodeContent += "|" + qrCodeService.getQrValidationCode(
                            baseSeed = transaction.cardUid!!,
                            initial = initialPos,
                            content = qrCodeContent
                        ).takeLast(properties.validationCodeLen)
                        qrCodeContent = ">>>$qrCodeContent"

                        // print qr
                        println("Printing O.R...")
                        posReportService.printReceipt(
                            terminalCode = properties.terminal,
                            username = properties.user,
                            request = PosReportDto(
                                transactionId = transaction.id!!,
                                templateFolder = properties.templateFolder,
                                eReportFolder = properties.eReportFolder,
                                qrContent = qrCodeContent,
                                printerPort = properties.printerPort,
                                reprint = false,
                                paymentGracePeriod = properties.paymentGracePeriod,
                                openCashDrawer = ""
                            )
                        )

                        parentView.posInfo.processed = true
                        parentView.frame.isEnabled = true
                        view.frame.dispose()
                    }

                }
            }
            processingState.processingInProgress.set(false)
        } else {
            JOptionPane.showConfirmDialog(view.frame, "Processing in progress...",
                "Payment", JOptionPane.DEFAULT_OPTION)
        }
    }

    fun btnLostTicketAction(view: PaymentView, parentView: ParentPosView) {
        parentView.posInfo.transaction!!.lostTicket = !parentView.posInfo.transaction!!.lostTicket!!
        computeParkingFee(view, parentView)
        updateDisplay(view, parentView)
    }

    fun btnDiscountInfoAction(view: PaymentView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction
        val discountType = discountTypeService.getDiscountType(transaction!!.discountType!!.id!!)
        if (discountType != null) {
            val discountInfoView = DiscountInfoView(
                view.frame, "${properties.appTitle} - Open Cashier Shift",
                DiscountInfoDto(
                    discountType = discountType.code ?: "",
                    discountName = transaction.discountName ?: "",
                    discountNo = transaction.discountNo ?: ""
                )
            )
            discountInfoView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
            val result = discountInfoView.showDialog()
            if (result.proceed) {
                val discountType = discountTypeService.getDiscountType(result.discountType)
                if (discountType != null) {
                    transaction.discountType = discountType
                    if (discountType.code == properties.noDiscount) {
                        transaction.discountName = null
                        transaction.discountNo = null
                    } else {
                        transaction.discountName = result.discountName
                        transaction.discountNo = result.discountNo
                    }

                }

                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            }

        } else {
            JOptionPane.showConfirmDialog(view.frame, "Error processing action.",
                "Payment", JOptionPane.DEFAULT_OPTION)
        }
    }

    fun btnCustomerInfoAction(view: PaymentView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction
        val customerInfoView = CustomerInfoView(view.frame, "${properties.appTitle} - Open Cashier Shift",
            CustomerInfoDto(
                name = transaction!!.customerName ?: "",
                address = transaction.customerAddress ?: "",
                tinNo = transaction.customerTin ?: "",
                businessStyle = transaction.customerBusiness ?: ""
            )
        )
        customerInfoView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = customerInfoView.showDialog()
        if (result.proceed) {
            if (result.name.isNotBlank()) {
                transaction.customerName = result.name
            } else if (transaction.customerName != null) {
                transaction.customerName = null
            }
            if (result.address.isNotBlank()) {
                transaction.customerAddress = result.address
            } else if (transaction.customerAddress != null) {
                transaction.customerAddress = null
            }
            if (result.tinNo.isNotBlank()) {
                transaction.customerTin = result.tinNo
            } else if (transaction.customerTin != null) {
                transaction.customerTin = null
            }
            if (result.businessStyle.isNotBlank()) {
                transaction.customerBusiness = result.businessStyle
            } else if (transaction.customerBusiness != null) {
                transaction.customerBusiness = null
            }

            updateDisplay(view, parentView)
        }
    }

    fun btnUpdateNotesAction(view: PaymentView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction
        val updateNotesView = UpdateNotesView(view.frame, "${properties.appTitle} - Open Cashier Shift",
            transaction!!.notes)
        updateNotesView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = updateNotesView.showDialog()
        if (result.proceed) {
            if (result.notes.isNotBlank()) {
                transaction.notes = result.notes
            } else if (transaction.notes != null) {
                transaction.notes = null
            }

            updateDisplay(view, parentView)
        }
    }

    fun btnPaymentTypeAction(view: PaymentView, parentView: ParentPosView) {
        if (!featureService.isFeatureEnabled("PaymentType")) {
            return
        }

        val transaction = parentView.posInfo.transaction
        var paymentType = paymentTypeService.getPaymentType(transaction!!.paymentType!!.id!!)
        if (paymentType != null) {
            val paymentTypeView = PaymentTypeView(
                view.frame, "${properties.appTitle} - Open Cashier Shift",
                PaymentTypeDto(
                    paymentType = paymentType.code ?: "",
                    refNo = transaction.paymentRefNo ?: ""
                )
            )
            paymentTypeView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
            val result = paymentTypeView.showDialog()
            if (result.proceed) {
                paymentType = paymentTypeService.getPaymentType(result.paymentType)
                if (paymentType != null) {
                    transaction.paymentType = paymentType
                    transaction.paymentRefNo = result.refNo.ifBlank { null }
                }

                //computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            }
        } else {
            JOptionPane.showConfirmDialog(view.frame, "Error processing action.",
                "Payment", JOptionPane.DEFAULT_OPTION)
        }

    }

    fun cancelTransaction(view: PaymentView, parentView: ParentPosView) {
        val confirm = JOptionPane.showConfirmDialog(
            view.frame, "Cancel Transaction?",
            "Payment", JOptionPane.YES_NO_OPTION
        )
        if (confirm == JOptionPane.YES_OPTION) {
            // retrieve transaction record
            val transaction = parentView.posInfo.transaction!!
            CoroutineScope(Dispatchers.Default).launch {
                if (parentView.posInfo.updateStatusIfCanceled) {
                    posService.cancelTransaction(properties.terminal, properties.user, transaction)
                }
                parentView.posInfo.transaction = null
                parentView.posInfo.updateStatusIfCanceled = false
                CoroutineScope(Dispatchers.Swing).launch {
                    parentView.frame.isEnabled = true
                    view.frame.dispose()
                }
            }

            customerDisplayService.clearDisplay()
        }
    }

    fun saveAndPrint(view: PaymentView, parentView: ParentPosView) {
        if (processingState.processingInProgress.compareAndSet(false,true)) {
            val confirm = JOptionPane.showConfirmDialog(
                view.frame, "Proceed with save and print?",
                "Payment", JOptionPane.YES_NO_OPTION
            )
            if (confirm == JOptionPane.YES_OPTION) {
                CoroutineScope(Dispatchers.Default).launch {
                    // retrieve transaction record
                    val transaction = parentView.posInfo.transaction
                    if (transaction != null) {
                        val terminal = terminalService.getTerminal(properties.terminal)

                        if (transaction.gracePeriod!!) {
                            posService.updateGracePeriod(properties.terminal, properties.user, transaction)
                            parentView.posInfo.processed = true
                            parentView.frame.isEnabled = true
                            view.frame.dispose()
                            parentView.updateDisplay()

                            customerDisplayService.displayThankYou()
                            takeExitSnapshotAndOpenBarrier(transaction)

                        } else {
                            if (transaction.amountTendered!! >= transaction.totalAmount!!) {
                                val cashier = userAccessService.getUserAccess(properties.user)
                                // update values
                                transaction.status = RetailTransactionStatus.Paid
                                transaction.cashier = cashier

                                posService.updatePayment(properties.terminal, properties.user, transaction)

                                posService.updatePreviousTransaction(properties.terminal, properties.user, transaction)

                                // print receipt
                                // compute qr code content
                                var qrCodeContent = "${transaction.cardUid!!}|${properties.terminal}|" +
                                        utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
                                qrCodeContent += "|" + qrCodeService.getQrValidationCode(
                                    baseSeed = transaction.cardUid!!,
                                    initial = initialPos,
                                    content = qrCodeContent
                                ).takeLast(properties.validationCodeLen)
                                qrCodeContent = ">>>$qrCodeContent"

                                // print qr
                                println("Printing O.R...")
                                posReportService.printReceipt(
                                    terminalCode = properties.terminal,
                                    username = properties.user,
                                    request = PosReportDto(
                                        transactionId = transaction.id!!,
                                        templateFolder = properties.templateFolder,
                                        eReportFolder = properties.eReportFolder,
                                        qrContent = qrCodeContent,
                                        printerPort = properties.printerPort,
                                        reprint = false,
                                        paymentGracePeriod = properties.paymentGracePeriod,
                                        openCashDrawer = properties.openCashDrawer
                                    )
                                )

                                parentView.posInfo.processed = true
                                parentView.frame.isEnabled = true
                                view.frame.dispose()
                                parentView.updateDisplay()

                                customerDisplayService.displayThankYou()

                                // check if exit terminal
                                if (terminal!!.terminalType == TerminalType.Exit) {
                                    takeExitSnapshotAndOpenBarrier(transaction)
                                }

                            } else {
                                CoroutineScope(Dispatchers.Swing).launch {
                                    JOptionPane.showConfirmDialog(
                                        view.frame, "Amount Tendered less than Total Amount.",
                                        "Payment", JOptionPane.DEFAULT_OPTION
                                    )
                                }
                                println("Amount Tendered less than Total Amount...")
                            }
                        }

                    } else {
                        CoroutineScope(Dispatchers.Swing).launch {
                            JOptionPane.showConfirmDialog(
                                view.frame, "Error processing payment.",
                                "Payment", JOptionPane.DEFAULT_OPTION
                            )
                        }
                    }

                }
            }
            processingState.processingInProgress.set(false)
        } else {
            JOptionPane.showConfirmDialog(view.frame, "Processing in progress...",
                "Payment", JOptionPane.DEFAULT_OPTION)
        }
    }

    private fun takeExitSnapshotAndOpenBarrier(transaction: RetailTransaction) {
        // snapshot
        if (properties.takeSnapshot) {
            println("Taking snapshot...")
            snapshotService.takeSnapshotsAndSave(
                SnapshotDto(
                    requestId = transaction.id!!,
                    snapshotType = SnapshotType.Exit,
                    curlCommand = properties.curlCommand,
                    snapshotImageFolder = properties.snapshotImageFolder,
                    ipCameraType1 = properties.ipCameraExitType1,
                    ipCameraAddress1 = properties.ipCameraExitAddress1,
                    ipCameraUsername1 = properties.ipCameraExitUsername1,
                    ipCameraPassword1 = properties.ipCameraExitPassword1,
                    dualCamera = properties.dualCamera,
                    ipCameraType2 = properties.ipCameraExitType2,
                    ipCameraAddress2 = properties.ipCameraExitAddress2,
                    ipCameraUsername2 = properties.ipCameraExitUsername2,
                    ipCameraPassword2 = properties.ipCameraExitPassword2
                )
            )
        }

        // barrier open request
        println("Opening barrier...")
        barrierService.openBarrier(
            BarrierDto(
                relayRequestFolder = properties.relayRequestFolder,
                relayNo = properties.relayNoExit,
                relayActiveDuration = properties.relayActiveDuration
            )
        )
    }

}