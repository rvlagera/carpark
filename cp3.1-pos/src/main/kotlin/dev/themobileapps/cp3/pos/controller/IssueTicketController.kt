package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.BarrierDto
import dev.themobileapps.cp3.core.dto.DispenserReportDto
import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.dto.SnapshotDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.enums.SnapshotType
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.service.CustomerDisplayService
import dev.themobileapps.cp3.pos.view.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*
import javax.swing.JOptionPane

@Controller
class IssueTicketController(
    private val properties: AppProperties,
    private val parkerTypeService: ParkerTypeService,
    private val systemParameterService: SystemParameterService,
    private val qrCodeService: QrCodeService,
    private val dispenserReportService: DispenserReportService,
    private val snapshotService: SnapshotService,
    private val barrierService: BarrierService,
    private val posService: PosService,
    private val utilityService: UtilityService,
    private val customerDisplayService: CustomerDisplayService
) {

    var processing = false

    fun saveTransaction(view: IssueTicketView, parentView: ParentPosView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Issue ticket and create record (" +
                "${view.txtPlateNo.text})?",
            "Issue Ticket", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            parentView.transaction = null
            processing = true

            CoroutineScope(Dispatchers.Default).launch {
                // create retail transaction record
                val transaction = saveEntry(view.txtPlateNo.text, view.cbParkerType.selectedItem.toString())
                if (transaction != null) {
                    // compute qr code content
                    var qrCodeContent = "${transaction.cardUid!!}|${properties.terminal}|" +
                            utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
                    qrCodeContent += "|" + qrCodeService.getQrValidationCode(
                        baseSeed = transaction.cardUid!!,
                        initial = 0x02,
                        content = qrCodeContent
                    ).takeLast(properties.validationCodeLen)

                    // print qr, use dispenser report service
                    println("Printing QR Code...")
                    dispenserReportService.printQrCode(properties.terminal,
                        DispenserReportDto(
                            transaction.id!!,
                            properties.issueTicketTemplate,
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
                                ipCameraType1 = properties.ipCameraEntryType1,
                                ipCameraAddress1 = properties.ipCameraEntryAddress1,
                                ipCameraUsername1 = properties.ipCameraEntryUsername1,
                                ipCameraPassword1 = properties.ipCameraEntryPassword1,
                                dualCamera = properties.dualCamera,
                                ipCameraType2 = properties.ipCameraEntryType2,
                                ipCameraAddress2 = properties.ipCameraEntryAddress2,
                                ipCameraUsername2 = properties.ipCameraEntryUsername2,
                                ipCameraPassword2 = properties.ipCameraEntryPassword2
                            )
                        )
                    }

                    // barrier open request
                    println("Opening barrier...")
                    barrierService.openBarrier(
                        BarrierDto(
                            relayRequestFolder = properties.relayRequestFolder,
                            relayNo = properties.relayNoEntry,
                            relayActiveDuration = properties.relayActiveDuration
                        )
                    )

                }

                view.txtPlateNo.text = ""
                view.cbParkerType.selectedIndex = view.parkerTypes.indexOf(getDefaultParkerType())

                processing = false
            }

        }

    }

    fun cancelTransaction(view: IssueTicketView, parentView: ParentPosView) {
        parentView.posInfo.transaction = null
        parentView.posInfo.updateStatusIfCanceled = false
        parentView.frame.isEnabled = true
        view.frame.dispose()

        customerDisplayService.clearDisplay()
    }

    private fun saveEntry(plateNo: String, parkerType: String): RetailTransaction? {
        val transactionReq = RetailTransactionDto().apply {
            payUponEntry = false
            timeOfEntry = utilityService.getNow().withSecond(0).withNano(0)
            // replace with id after saving
            cardUid = utilityService.formatDate(utilityService.getNow(), "MM/dd HH:mm:ss")
            this.plateNo = plateNo
            this.parkerType = parkerType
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
            paymentType = getDefaultPaymentType()
        }

        return posService.saveEntry(properties.terminal, transactionReq)
    }

    fun getParkerTypeCodes(): Array<String> {
        val result = mutableListOf<String>()

        val parkerTypes = parkerTypeService.getAllParkerType()
        for (parkerType in parkerTypes) {
            result.add(parkerType.code ?: "")
        }

        return  result.toTypedArray()
    }

    fun getDefaultParkerType(): String {
        return systemParameterService.getParameterValue("Default Retail Parker Type") ?: ""
    }

    fun getDefaultPaymentType(): String {
        return systemParameterService.getParameterValue("Default Payment Type") ?: ""
    }

    fun getNow(): LocalDateTime {
        return utilityService.getNow()
    }

}