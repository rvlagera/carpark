package dev.themobileapps.cp3.core.service

import org.springframework.stereotype.Service
import java.security.MessageDigest

@Service
class QrCodeService {

    fun getQrValidationCode(baseSeed: String, initial: Byte, content: String?): String {
        var result = ""
        if (content != null) {
            // get parity
            val parity = content.toByteArray().map { byte -> byte.toUByte().toInt() }
                .fold(initial.toUByte().toInt()) { acc, element -> acc xor element }
            // parity to base seed
            val seed = baseSeed + ("00" + parity.toString(16).uppercase()).takeLast(2)
            val md = MessageDigest.getInstance("MD5")
            md.update(seed.toByteArray())
            val digest = md.digest()
            for (b in digest) {
                result += String.format("%02X", b)
            }
            result = result.uppercase()
        }
        return result
    }

    fun isValidQrCode( initial: Byte, content: String?): Boolean {
        var result = false
        if (content != null) {
            // get validation code
            val lastPos = content.lastIndexOf("|")
            val validationCode = content.substring(lastPos + 1)
            val toValidate = content.substring(0, lastPos)
            val firstPos = toValidate.indexOf("|")
            val baseSeed = toValidate.substring(0, firstPos)

            // get parity
            val parity = toValidate.toByteArray().map { byte -> byte.toUByte().toInt() }
                .fold(initial.toUByte().toInt()) { acc, element -> acc xor element }
            // parity to base seed
            val seed = baseSeed + ("00" + parity.toString(16).uppercase()).takeLast(2)
            val md = MessageDigest.getInstance("MD5")
            md.update(seed.toByteArray())
            val digest = md.digest()
            var digestHex = ""
            for (b in digest) {
                digestHex += String.format("%02X", b)
            }
            if (validationCode == digestHex.takeLast(validationCode.length)) {
                result = true
            }
        }
        return result
    }

}