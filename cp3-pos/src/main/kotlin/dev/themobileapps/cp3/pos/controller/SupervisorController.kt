package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.service.SupervisorService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.SupervisorView
import org.springframework.stereotype.Controller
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
        supervisorService.openShift(properties.terminal, properties.user, "errol", BigDecimal(100))
    }
}