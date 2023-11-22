package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.service.SupervisorService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.OpenShiftView
import dev.themobileapps.cp3.pos.view.SupervisorView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.awt.Dialog
import javax.swing.JOptionPane

@Controller
class SupervisorController(
    private val properties: AppProperties,
    private val supervisorService: SupervisorService
) {

    fun openDay(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Open Transaction Day?",
            "Open Transaction Day", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            println("Opening Transaction Day...")
            CoroutineScope(Dispatchers.Default).launch {
                supervisorService.openDay(properties.terminal, properties.user)
            }
        }
    }

    fun openShift(view: SupervisorView) {
        val openShiftView = OpenShiftView(view.frame, "${properties.appTitle} - Open Cashier Shift")
        openShiftView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = openShiftView.showDialog()
        if (result.proceed) {
            val confirm = JOptionPane.showConfirmDialog(view.frame, "Open Cashier Shift (${result.cashier} - ${result.cashFund})?",
                "Open Cashier Shift", JOptionPane.YES_NO_OPTION)
            if (confirm == JOptionPane.YES_OPTION) {
                CoroutineScope(Dispatchers.Default).launch {
                    supervisorService.openShift(properties.terminal, properties.user, result.cashier, result.cashFund)
                }
            }
        }
    }

}