package dev.themobileapps.cp3.core.service

import org.springframework.stereotype.Service
import java.io.DataOutputStream
import java.io.FileOutputStream
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class PrinterService {

    fun printReport(lines: List<String>) {

    }

    fun printReport(lines: List<String>, printerPort: String, openCashDrawer: String = "") {
        println("Printing QR...")
        val linefeed = "\n"

        try {
            val stream = FileOutputStream(printerPort)

            DataOutputStream(stream).use { out ->
                // reset
                out.write(byteArrayOf(0x1b, 0x40))
                // font a
                out.write(byteArrayOf(0x1b, 0x21, 0x00))
                // bold on
//                out.write(byteArrayOf(0x1b, 0x21, 0x08))

                lines.forEach { line ->
                    val match = Regex("<<qr:(.*)>>").find(line)
                    if (match != null) {
                        val content = match.groupValues[1]
                        // center text
                        out.write(byteArrayOf(0x1b, 0x61, 0x01))
                        out.write(toQrCode(content))
                        // left justified text
                        out.write(byteArrayOf(0x1b, 0x61, 0x00))

                    } else {
                        out.write((line + linefeed).toByteArray())
                    }
                }

                // 0x1b, 0x64, 0x01, 0x1d, 0x56, 0x4
                for (byte in arrayOf(0x1b, 0x64, 0x01, 0x1d, 0x56, 0x42)) {
                    out.write(byte)
                }
                out.writeByte(0x00)

                if (openCashDrawer.isNotEmpty()) {
                    for (hex in openCashDrawer.split(",")) {
//                        println(hex.toInt(16))
                        out.write(hex.toInt(16))
                    }
                }

                // reset
                out.write(byteArrayOf(0x1b, 0x40))
            }

        } catch (e: IOException) {
            throw RuntimeException(e)
        }

    }

}