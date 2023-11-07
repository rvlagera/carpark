package dev.themobileapps.cp3.scanner.config

data class SerialPort(
    val comPort: String,
    val baudRate: Int,
    val dataBits: Int,
    val stopBits: Int,
    val parity: String
) {

    override fun toString(): String {
        return "SerialPort(comPort='$comPort', baudRate=$baudRate, dataBits=$dataBits, stopBits=$stopBits, parity='$parity')"
    }
}