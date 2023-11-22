package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.CashierView
import dev.themobileapps.cp3.pos.view.ReprintOrView
import dev.themobileapps.cp3.pos.view.ReprintVoidView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.awt.Dialog

@Controller
class CashierController(
    private val properties: AppProperties
) {

    fun reprintOr(view: CashierView) {
        val reprintOrView = ReprintOrView(view.frame, "${properties.appTitle} - Reprint O.R.")
        reprintOrView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = reprintOrView.showDialog()
        if (result.proceed) {
            CoroutineScope(Dispatchers.Default).launch {
                println("Reprint O.R...")
            }
        }
    }

    fun reprintVoid(view: CashierView) {
        val reprintVoidView = ReprintVoidView(view.frame, "${properties.appTitle} - Reprint Void")
        reprintVoidView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = reprintVoidView.showDialog()
        if (result.proceed) {
            CoroutineScope(Dispatchers.Default).launch {
                println("Reprint Void...")
            }
        }
    }
}