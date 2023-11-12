package dev.themobileapps.cp3.relay.utility

import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Component
class AppUtility {

    fun formatDateTime(ldt: LocalDateTime?, format: String = "yyyy-MM-dd HH:mm:ss"): String {
        if (ldt == null) return ""

        return DateTimeFormatter.ofPattern(format).format(ldt)
    }

    fun parseDateTime(dateTimeStr: String, pattern: String = "yyyy-MM-dd HH:mm:ss"): LocalDateTime {
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(pattern))
    }

}