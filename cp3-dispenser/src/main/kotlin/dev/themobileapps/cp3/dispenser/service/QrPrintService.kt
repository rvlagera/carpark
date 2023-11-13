package dev.themobileapps.cp3.dispenser.service

import dev.themobileapps.cp3.dispenser.config.AppProperties
import org.springframework.stereotype.Service
import java.io.*
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class QrPrintService(
    private val properties: AppProperties
) {

    val SEED_LENGTH = 8
    val sampleText = """
            |SEDA HOTEL VERTIS NORTH 
            |Entry Terminal
            |${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))}
            |<<qr:>>
            |Keep your ticket safe.
            |
            |
            |
            |
            |
        """.trimMargin()

    fun process() {
        println("Printing QR...")
        val linefeed = "\n"
        val facility = "SEDA HOTEL VERTIS NORTH"
        val terminal = properties.terminal
        var content = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        content += " " + getValidationCode(content)
        val additional = "Keep your ticket safe."

        try {
            val stream = FileOutputStream(properties.printerPort)

            DataOutputStream(stream).use { out ->
                // reset
                out.write(byteArrayOf(0x1b, 0x40))
                // font a
                out.write(byteArrayOf(0x1b, 0x21, 0x00))
                // bold on
                out.write(byteArrayOf(0x1b, 0x21, 0x08))

                // center
                out.write(byteArrayOf(0x1b, 0x61, 0x01))

                sampleText.lines().forEach { line ->
                    if (line.contains("<<qr:>>")) {
                        // qr code
                        out.write(toQrCode(content))

                    } else {
                        out.write((line + linefeed).toByteArray())
                    }
                }


                // 0x1b, 0x64, 0x01, 0x1d, 0x56, 0x4
                for (byte in arrayOf(0x1b, 0x64, 0x01, 0x1d, 0x56, 0x42)) {
                    out.write(byte)
                }
                out.writeByte(0x00)
            }


        } catch (e: IOException) {
            throw RuntimeException(e)
        }
    }

    private fun getValidationCode(content: String?): String {
        var result = ""
        if (content != null) {
            val source = content.repeat(5)
            val pos = content.substring(content.length-2).toInt()
            val seed = source.substring(pos..(pos+ SEED_LENGTH))
            val md = MessageDigest.getInstance("MD5")
            md.update(seed.toByteArray())
            val digest = md.digest()
            for (b in digest) {
                result += String.format("%02X", b)
            }
            result = result.substring(result.length - SEED_LENGTH).lowercase()
        }
        return result
    }

}