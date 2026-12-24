package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.service.ComputationService
import dev.themobileapps.cp3.core.service.ParkerTypeService
import dev.themobileapps.cp3.core.service.SystemParameterService
import dev.themobileapps.cp3.core.service.UtilityService
import dev.themobileapps.cp3.pos.view.TestParkingRateView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import java.text.ParseException
import java.time.LocalDateTime
import java.util.Date
import javax.swing.JFormattedTextField
import javax.swing.JOptionPane

@Controller
class TestParkingRateController(
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
    private val systemParameterService: SystemParameterService,
    private val utilityService: UtilityService
) {

    fun getParkerTypeCodes(): Array<String> {
        val result = mutableListOf<String>()

        val parkerTypes = parkerTypeService.getAllParkerType()
        for (parkerType in parkerTypes) {
            result.add(parkerType.code ?: "")
        }

        return result.toTypedArray()
    }

    fun getDefaultParkerType(): String {
        return systemParameterService.getParameterValue("Default Retail Parker Type") ?: ""
    }

    fun getNow(): LocalDateTime {
        return utilityService.getNow()
    }

    fun compute(view: TestParkingRateView) {
        val timeOfEntry = getDateTime(view, view.txtTimeOfEntry, "Entry date/time") ?: return
        val timeOfExit = getDateTime(view, view.txtTimeOfExit, "Exit date/time") ?: return
        val parkerTypeCode = view.cbParkerType.selectedItem?.toString()

        if (parkerTypeCode.isNullOrBlank()) {
            showError(view, "Parker type is required.")
            return
        }
        if (timeOfExit.isBefore(timeOfEntry)) {
            showError(view, "Exit date/time must not be before entry date/time.")
            return
        }

        view.btnCompute.isEnabled = false
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val parkerType = parkerTypeService.getParkerType(parkerTypeCode)
                if (parkerType == null) {
                    CoroutineScope(Dispatchers.Swing).launch {
                        showError(view, "Parker type record not found.")
                    }
                    return@launch
                }

                val parkingFee = computationService.computeParkingFee(
                    parkerType,
                    timeOfEntry,
                    timeOfExit
                )
                CoroutineScope(Dispatchers.Swing).launch {
                    view.txtParkingRate.value = parkingFee.amount
                    view.txtRateCodes.text = parkingFee.rateCodes.trim()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                CoroutineScope(Dispatchers.Swing).launch {
                    showError(view, "Error computing parking rate.")
                }
            } finally {
                CoroutineScope(Dispatchers.Swing).launch {
                    view.btnCompute.isEnabled = true
                }
            }
        }
    }

    private fun getDateTime(
        view: TestParkingRateView,
        field: JFormattedTextField,
        fieldName: String
    ): LocalDateTime? {
        if (field.text.isBlank()) {
            showError(view, "$fieldName is required.")
            return null
        }

        return try {
            field.commitEdit()
            val date = field.value as? Date
            if (date == null) {
                showError(view, "$fieldName is required.")
                null
            } else {
                utilityService.dateToLocalDateTime(date).withSecond(0).withNano(0)
            }
        } catch (e: ParseException) {
            showError(view, "$fieldName must use MM/dd/yyyy hh:mm AM/PM format.")
            null
        }
    }

    private fun showError(view: TestParkingRateView, message: String) {
        JOptionPane.showMessageDialog(
            view,
            message,
            "Test Parking Rate",
            JOptionPane.ERROR_MESSAGE
        )
    }
}
