package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.service.SupervisorService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.OpenShiftView
import dev.themobileapps.cp3.pos.view.SupervisorView
import org.springframework.stereotype.Controller
import java.awt.Dialog
import java.math.BigDecimal

@Controller
class SupervisorController(
    private val properties: AppProperties,
    private val supervisorService: SupervisorService
) {

    fun openDay(view: SupervisorView) {
        supervisorService.openDay(properties.terminal, properties.user)
    }

    fun openShift(view: SupervisorView) {
        val openShiftView = OpenShiftView(view.frame, "${properties.appTitle} - Open Shift")
        openShiftView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = openShiftView.showDialog()
        if (result.openShift) {
            println(result)
//            supervisorService.openShift(properties.terminal, properties.user, result.cashier, result.cashFund)
        }
    }
}