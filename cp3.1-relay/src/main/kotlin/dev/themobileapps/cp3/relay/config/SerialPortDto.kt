package dev.themobileapps.cp3.relay.config

data class SerialPortDto(
    val comPort: String,
    val baudRate: Int,
    val dataBits: Int,
    val stopBits: Int,
    val parity: String
)