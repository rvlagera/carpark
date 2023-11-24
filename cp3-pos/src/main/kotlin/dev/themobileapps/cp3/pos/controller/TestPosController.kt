package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.service.ComputationService
import dev.themobileapps.cp3.core.service.DispenserService
import dev.themobileapps.cp3.core.service.ParkerTypeService
import dev.themobileapps.cp3.core.service.RetailTransactionService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.TestPosView
import jssc.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import java.time.LocalDateTime

@Controller
class TestPosController(
    private val properties: AppProperties,
    private val dispenserService: DispenserService,
    private val retailTransactionService: RetailTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService
) {

    var processing = false
    val initialDispenser: Byte = 0x02
    val initialPos: Byte = 0x03

    fun newTransaction(view: TestPosView) {
        if (processing) return
        processing = true
        view.transaction = null

        CoroutineScope(Dispatchers.IO).launch {
            println("Opening Serial Port...")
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
                delay(500)
            }

            val qrCodeData = port.readString()
            println(qrCodeData)

            port.closePort()
            println("Closing Serial Port...")

            // get last position of |, remove validation, verify
            if (dispenserService.isValidQrCode(initialDispenser, qrCodeData)) {
                // retrieve transaction record
                val transactionId = qrCodeData.take(qrCodeData.indexOf("|")).toInt(16)
                val transaction = retailTransactionService.getRetailTransaction(transactionId)
                if (transaction != null) {
                    // get parker type
                    val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                    if (parkerType != null) {
                        // compute amount due
                        val timeOfPayment = LocalDateTime.now()
                        val parkingFee = computationService.computeParkingFee(parkerType, transaction.timeOfEntry!!, timeOfPayment)
                        if (!parkingFee.gracePeriod) {
                            // update record
                            transaction.timeOfPayment = timeOfPayment
                            transaction.totalAmount = parkingFee.amount
                            transaction.parkingDuration = parkingFee.actualDuration

                            // update display
                            view.transaction = transaction
                            view.txtAmountDue.value = parkingFee.amount
                            view.txtPlateNo.isEnabled = true
                            view.txtAmountTendered.isEnabled = true
                            view.btnSavePrint.isEnabled = true
                            view.btnViewSnapshot.isEnabled = true
                        } else {
                            println("Within Grace Period of Parker Type ${parkerType.code}...")
                        }
                    } else {
                        println("ParkerType record (${transaction.parkerType!!.id!!}) not found...")
                    }

                } else {
                    println("RetailTransaction record (${transactionId}) not found...")
                }

            } else {
                println("Invalid QR Code...")
            }

            view.btnNewTrans.isEnabled = true
            view.btnNewTrans.requestFocus()
            processing = false
        }

    }

    fun saveAndPrint(view: TestPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            // retrieve transaction record
            val transaction = view.transaction
            if (transaction != null) {
                // update values
                transaction.amountTendered = BigDecimal(view.txtAmountTendered.value.toString())

                // print receipt
                // clear display
            }

        }
    }

    fun viewSnapshot(view: TestPosView) {

    }

}