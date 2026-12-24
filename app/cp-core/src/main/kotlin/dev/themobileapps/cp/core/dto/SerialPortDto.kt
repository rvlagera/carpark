package dev.themobileapps.cp.core.dto

data class SerialPortDto(
    val comPort: String,
    val baudRate: Int,
    val dataBits: Int,
    val stopBits: Int,
    val parity: String
)