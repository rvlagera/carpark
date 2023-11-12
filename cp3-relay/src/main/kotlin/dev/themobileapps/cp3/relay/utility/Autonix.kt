package dev.themobileapps.cp3.relay.utility


private const val STX: Byte = 0x02
private const val ETX: Byte = 0x03

fun getAutonixFormat(data: ByteArray): ByteArray {
    val result = mutableListOf<Byte>()

    // get xor of data
    val parity = data.map { byte -> byte.toUByte().toInt() }
        .fold(STX.toUByte().toInt()) { acc, element -> acc xor element }

    // convert to 2 digit hex string
    val parityStr = ("00" + parity.toString(16).uppercase()).takeLast(2)

    var index = 0
    result.add(STX)
    for (byte in data) {
        result.add(byte)
    }
    for (byte in parityStr.toByteArray()) {
        result.add(byte)
    }
    result.add(ETX)

    print("Formatted Data: ")
    result.forEach { byte -> print(byte.toUByte().toInt().toString(16) + " ") }
    println()

    return result.toByteArray()
}
