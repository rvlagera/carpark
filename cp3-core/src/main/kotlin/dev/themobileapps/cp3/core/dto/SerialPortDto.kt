package dev.themobileapps.cp3.core.dto

data class SerialPortDto(
    val comPort: String,
    val baudRate: Int,
    val dataBits: Int,
    val stopBits: Int,
    val parity: String
)