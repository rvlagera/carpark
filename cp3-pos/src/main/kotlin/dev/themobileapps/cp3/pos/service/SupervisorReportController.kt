package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.core.service.PosReportService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.SupervisorReportView
import org.springframework.stereotype.Controller

@Controller
class SupervisorReportController(
    private val properties: AppProperties,
    private val posReportService: PosReportService
) {

    fun shiftSummary(view: SupervisorReportView) {
//        posReportService.printSalesSummary(properties.terminal, properties.user, properties.templateFolder)
    }

    fun xReading(view: SupervisorReportView) {

    }

    fun zReading(view: SupervisorReportView) {

    }

    fun eJournal(view: SupervisorReportView) {

    }
}