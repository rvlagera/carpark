package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.enums.TerminalStatus
import dev.themobileapps.cp3.core.service.SupervisorService
import dev.themobileapps.cp3.core.service.TerminalService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.OpenShiftView
import dev.themobileapps.cp3.pos.view.SupervisorView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import java.awt.Dialog
import javax.swing.JOptionPane

@Controller
class SupervisorController(
    private val properties: AppProperties,
    private val supervisorService: SupervisorService,
    private val terminalService: TerminalService
) {

    fun openDay(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Open Transaction Day?",
            "Open Transaction Day", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            CoroutineScope(Dispatchers.Default).launch {
                val processResult = supervisorService.openDay(
                    terminalCode = properties.terminal,
                    username = properties.user
                )
                if (processResult.processed) {
                    setHeaderDisplayAndButtonStatus(view)
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, "Transaction Day opened.",
                            "Open Transaction Day", JOptionPane.DEFAULT_OPTION)
                    }
                } else {
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                            "Open Transaction Day", JOptionPane.ERROR_MESSAGE)
                    }
                }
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
                    val processResult = supervisorService.openShift(
                        terminalCode = properties.terminal,
                        username = properties.user,
                        cashier = result.cashier,
                        cashFund = result.cashFund
                    )
                    if (processResult.processed) {
                        setHeaderDisplayAndButtonStatus(view)
                        CoroutineScope(Dispatchers.Swing).launch {
                            JOptionPane.showConfirmDialog(view.frame, "Cashier Shift opened.",
                                "Open Cashier Shift", JOptionPane.DEFAULT_OPTION)
                        }
                    } else {
                        CoroutineScope(Dispatchers.Swing).launch {
                            JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                                "Open Cashier Shift", JOptionPane.ERROR_MESSAGE)
                        }
                    }
                }
            }
        }
    }

    fun closeShift(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Close Cashier Shift (${properties.user})?",
            "Close Cashier Shift", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            CoroutineScope(Dispatchers.Default).launch {
                val processResult = supervisorService.closeShift(
                    terminalCode = properties.terminal,
                    username = properties.user
                )
                if (processResult.processed) {
                    setHeaderDisplayAndButtonStatus(view)
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, "Cashier Shift closed.",
                            "Close Cashier Shift", JOptionPane.ERROR_MESSAGE)
                    }
                } else {
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                            "Close Cashier Shift", JOptionPane.ERROR_MESSAGE)
                    }
                }
            }
        }
    }

    fun closeDay(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Close Transaction Day?",
            "Close Transaction Day", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            CoroutineScope(Dispatchers.Default).launch {
                val processResult = supervisorService.closeDay(properties.terminal, properties.user)
                if (processResult.processed) {
                    setHeaderDisplayAndButtonStatus(view)
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, "Transaction Day closed.",
                            "Close Transaction Day", JOptionPane.DEFAULT_OPTION)
                    }
                } else {
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                            "Close Transaction Day", JOptionPane.ERROR_MESSAGE)
                    }
                }
            }
        }
    }

    fun reports(view: SupervisorView) {

    }

    fun reprintOr(view: SupervisorView) {

    }

    fun voidOr(view: SupervisorView) {

    }

    fun reprintVoid(view: SupervisorView) {

    }

    fun backupDatabase(view: SupervisorView) {

    }

    fun setHeaderDisplayAndButtonStatus(view: SupervisorView) {
        CoroutineScope(Dispatchers.Default).launch {
            val terminal = terminalService.getTerminal(properties.terminal)
            if (terminal != null) {
                CoroutineScope(Dispatchers.Swing).launch {
                    when (terminal.status!!) {
                        TerminalStatus.DayClose -> {
                            view.lblHeader.text = "Transaction Day Close"
                            view.btnOpenDay.isEnabled = true
                            view.btnOpenShift.isEnabled = false
                            view.btnCloseShift.isEnabled = false
                            view.btnCloseDay.isEnabled = false
                        }
                        TerminalStatus.DayOpen -> {
                            view.lblHeader.text = "Transaction Day Open"
                            view.btnOpenDay.isEnabled = false
                            view.btnOpenShift.isEnabled = true
                            view.btnCloseShift.isEnabled = false
                            view.btnCloseDay.isEnabled = true
                        }
                        TerminalStatus.ShiftOpen -> {
                            view.lblHeader.text = "Transaction Shift Open"
                            view.btnOpenDay.isEnabled = false
                            view.btnOpenShift.isEnabled = false
                            view.btnCloseShift.isEnabled = true
                            view.btnCloseDay.isEnabled = false
                        }
                    }
                }
            }
        }
    }
}