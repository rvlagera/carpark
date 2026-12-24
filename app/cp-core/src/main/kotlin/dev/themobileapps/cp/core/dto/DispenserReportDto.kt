package dev.themobileapps.cp.core.dto

data class DispenserReportDto(
    val transactionId: Int,
    val templateFile: String,
    val qrCodeContent: String,
    val printerPort: String
)