package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.ScanTicketView
import org.springframework.stereotype.Service
import javax.swing.JFrame
import javax.swing.JPanel

@Service
class ScanTicketController(
    private val properties: AppProperties
) {

    fun nextStage(view: ScanTicketView) {

    }
}