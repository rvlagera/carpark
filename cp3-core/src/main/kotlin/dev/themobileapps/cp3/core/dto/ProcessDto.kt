package dev.themobileapps.cp3.core.dto

data class ProcessDto(
    var processed: Boolean = false,
    var errorMessage: String = ""
)