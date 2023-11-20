package dev.themobileapps.cp3.core.dto

data class DispenserReportDto(
    val transactionId: Int,
    val templateFile: String,
    val qrCodeContent: String,
    val printerPort: String
)