package dev.themobileapps.cp.core.dto

data class ProcessDto(
    var processed: Boolean = false,
    var errorMessage: String = ""
)