package dev.themobileapps.cp3.relay.utility

import org.springframework.stereotype.Component
import java.util.function.IntBinaryOperator
import java.util.function.ToIntFunction

@Component
class Autonix {

    val STX: Byte = 0x02
    val ETX: Byte = 0x03

    fun formatData(data: ByteArray): ByteArray {
        val result = mutableListOf<Byte>()

        // get xor of data

        // get xor of data
        val parity = data.map { byte -> byte.toUByte().toInt() }
            .fold(STX.toUByte().toInt()) { result, element -> result xor element }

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
}