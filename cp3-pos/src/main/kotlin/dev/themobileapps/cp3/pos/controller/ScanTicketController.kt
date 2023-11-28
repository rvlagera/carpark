package dev.themobileapps.cp3.pos.controller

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
import javax.swing.JPanel

@Service
class ScanTicketController(
    private val properties: AppProperties,
    private val qrCodeService: QrCodeService,
    private val retailTransactionService: RetailTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
    private val userAccessService: UserAccessService,
    private val posService: PosService,
    private val posReportService: PosReportService,
    private val utilityService: UtilityService
) {

    var processing = false
    val initialDispenser: Byte = 0x02

    fun waitForScan(view: ScanTicketView, parentView: TestPosView) {
        if (processing) return
        processing = true
        parentView.transaction = null

        CoroutineScope(Dispatchers.IO).launch {
            println("Opening Serial Port ${properties.serialPort.comPort}...")
            val port = SerialPort(properties.serialPort.comPort)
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
            var dataAvailable = false
            port.addEventListener() { event ->
                if (event.isRXCHAR) {
                    dataAvailable = true
                }
            }

            while (!dataAvailable) {
                delay(300)
            }

            delay(200)
            val qrCodeData = port.readString().lines().first()
            println(qrCodeData)

            port.closePort()
            println("Closing Serial Port...")

            // validate qr code
            if (qrCodeService.isValidQrCode(initialDispenser, qrCodeData)) {
                // retrieve transaction record
                val transactionId = qrCodeData.take(qrCodeData.indexOf("|")).toInt(16)
                val transaction = retailTransactionService.getRetailTransaction(transactionId)
                if (transaction != null) {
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
                            parentView.frame.isEnabled = true
                            SnapshotView(parentView)
                            view.frame.dispose()

                        } else {
                            println("Within Grace Period of Parker Type ${parkerType.code}...")
                        }
                    } else {
                        println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                    }

                } else {
                    println("RetailTransaction record (${transactionId}) not found...")
                }

            } else {
                println("Invalid QR Code...")
            }

            processing = false
        }

    }

    fun nextStage(view: ScanTicketView) {

    }

}