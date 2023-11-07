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

    fun process() {
        println("Printing QR...")
        val linefeed = "\n"
        val facility = "SEDA HOTEL VERTIS NORTH"
        val terminal = properties.terminal
        var content = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        content += " " + getValidationCode(content)
        val additional = "Keep your ticket safe."

        try {
            val stream = FileOutputStream("LPT1")

            DataInputStream(ByteArrayInputStream(toQrCode(content))).use { `in` ->
                DataOutputStream(stream).use { out ->
                    // reset
                    out.write(byteArrayOf(0x1b, 0x40))
                    // font a
                    out.write(byteArrayOf(0x1b, 0x21, 0x00))
                    // bold on
                    out.write(byteArrayOf(0x1b, 0x21, 0x08))

                    // center
                    out.write(byteArrayOf(0x1b, 0x61, 0x01))

                    // facility
                    out.write((facility + linefeed).toByteArray())
                    // terminal
                    out.write((terminal + linefeed).toByteArray())

                    // qr code
                    while (`in`.available() != 0) {
                        out.write(`in`.readByte().toInt())
                    }

                    // content
                    out.write((content + linefeed).toByteArray())
                    // additional
                    out.write((additional + linefeed).toByteArray())

                    // spacer
                    repeat(5) {
//                            out.write((linefeed).toByteArray())
                        out.write(0x0A)
                    }

//                        0x1b, 0x64, 0x01, 0x1d, 0x56, 0x4
                    for (byte in arrayOf(0x1b, 0x64, 0x01, 0x1d, 0x56, 0x42)) {
                        out.write(byte)
                    }
                    out.writeByte(0x00)
                }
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

    /**
     * Compute bytes for printing QR code.
     *
     * @link Adapted from https://stackoverflow.com/questions/23577702/printing-qr-codes-through-an-esc-pos-thermal-printer/#29221432
     * @param content Contents of QR code
     * @return Bytes for command to send to printer
     */
    fun toQrCode(content: String): ByteArray {
        return QrCodeBuilder.create()
            .withModel(0x32.toByte(), 0x00.toByte())
            .withSize(0x08.toByte())
            .withErrorCorrection(0x33.toByte())
            .withContent(content, 0x30.toByte())
            .toBytes()
    }

    internal enum class QrCommand {
        MODEL,
        SIZE,
        ERROR_CORRECTION,
        STORE,
        CONTENT,
        PRINT
    }

    private class QrCodeBuilder private constructor() {
        private val commands: MutableMap<QrCommand, Any> = EnumMap(
            QrCommand::class.java
        )

        /**
         * Sets the model with the following bytes: `0x1d 0x28 0x6b 0x04 0x00 0x31 0x41 n1(x32) n2(x00)`.
         *
         * @param model [49 x31, model 1] [50 x32, model 2] [51 x33, micro qr code]
         * @param size  (x00 size of model)
         * @return this builder
         */
        fun withModel(model: Byte, size: Byte): QrCodeBuilder {
            commands[QrCommand.MODEL] =
                byteArrayOf(0x1d, 0x28, 0x6b, 0x04, 0x00, 0x31, 0x41, model, size)
            return this
        }

        /**
         * Sets the size with the following bytes: `0x1d 0x28 0x6b 0x03 0x00 0x31 0x43 n`.
         *
         * @param size depends on the printer
         * @return this builder
         */
        fun withSize(size: Byte): QrCodeBuilder {
            commands[QrCommand.SIZE] =
                append(0x43.toByte(), size)
            return this
        }

        /**
         * Sets the error correction with the following bytes: `0x1d 0x28 0x6b 0x03 0x00 0x31 0x43 n`.
         *
         * @param errorCorrection [48 x30 -> 7%] [49 x31-> 15%] [50 x32 -> 25%] [51 x33 -> 30%]
         * @return this builder
         */
        fun withErrorCorrection(errorCorrection: Byte): QrCodeBuilder {
            commands[QrCommand.ERROR_CORRECTION] =
                append(0x45.toByte(), errorCorrection)
            return this
        }

        /**
         * Sets the content.
         *
         * @param content the content to set
         * @param print   the print byte
         * @return this builder
         */
        fun withContent(content: String, print: Byte): QrCodeBuilder {
            // QR Code: Store the data in the symbol storage area
            // Hex      1D    28    6B    pL    pH    31            50            30            d1...dk
            // https://reference.epson-biz.com/modules/ref_escpos/index.php?content_id=143
            //          1D    28    6B    pL    pH    cn(49->x31)   fn(80->x50)   m(48->x30)    d1...dk
            val contentLength = content.length + 3
            val length = (contentLength % 256).toByte()
            val height = (contentLength / 256).toByte()
            commands[QrCommand.STORE] =
                byteArrayOf(0x1d, 0x28, 0x6b, length, height, 0x31, 0x50, print)
            commands[QrCommand.CONTENT] = content.toByteArray()
            commands[QrCommand.PRINT] =
                append(0x51.toByte(), print)
            return this
        }

        fun toBytes(): ByteArray {

            check(commands.size == QrCommand.values().size) { "Not all commands given." }
            var result = ByteArray(0)
            var previousSize = 0;
            for (value in commands.values) {
                val current = value as ByteArray
                previousSize = result.size
                result = result.copyOf(result.size + current.size)
                System.arraycopy(current, 0, result, previousSize, current.size)
            }
            return result
        }

        companion object {
            /**
             * Creates a new builder.
             *
             * @return a builder
             */
            fun create(): QrCodeBuilder {
                return QrCodeBuilder()
            }

            /**
             * Generates a `byte[]` array appended with the two `byte` arguments.
             *
             * @param penultimate the penultimate byte
             * @param last        the last byte
             * @return a `byte[]` array starting with (@code 0x1d 0x28 0x6b 0x03 0x00 0x31)
             */
            private fun append(penultimate: Byte, last: Byte): ByteArray {
                return byteArrayOf(0x1d, 0x28, 0x6b, 0x03, 0x00, 0x31, penultimate, last)
            }
        }
    }

}