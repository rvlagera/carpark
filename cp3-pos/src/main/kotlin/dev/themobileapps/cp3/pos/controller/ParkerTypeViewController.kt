package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.service.ParkerTypeService
import dev.themobileapps.cp3.pos.config.AppProperties
import org.springframework.stereotype.Controller

@Controller
class ParkerTypeViewController(
    private val properties: AppProperties,
    private val parkerTypeService: ParkerTypeService
) {

    fun getParkerTypeCodes(): Array<String> {
        val result = mutableListOf<String>()

        val parkerTypes = parkerTypeService.getAllParkerType()
        for (parkerType in parkerTypes) {
            result.add(parkerType.code ?: "")
        }

        return  result.toTypedArray()
    }
}