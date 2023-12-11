package dev.themobileapps.cp3.core.dto

data class PosReportDto(
    val transactionId: Int,
    val templateFolder: String,
    val eReportFolder: String,
    val qrContent: String,
    val printerPort: String,
    val reprint: Boolean,
    val paymentGracePeriod: Int,
    val openCashDrawer: String
)