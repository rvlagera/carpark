package dev.themobileapps.cp3.relay.utility

import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Component
class AppUtility {

    fun formatDateTime(ldt: LocalDateTime?): String {
        return formatDateTime(ldt, "yyyy-MM-dd HH:mm:ss")
    }

    fun formatDateTime(ldt: LocalDateTime?, format: String): String {
        if (ldt == null) return ""

        return DateTimeFormatter.ofPattern(format).format(ldt)
    }

    fun parseDateTime(dateTimeStr: String): LocalDateTime {
        return parseDateTime(dateTimeStr, "yyyy-MM-dd HH:mm:ss")
    }

    fun parseDateTime(dateTimeStr: String, pattern: String): LocalDateTime {
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern(pattern))
    }

}