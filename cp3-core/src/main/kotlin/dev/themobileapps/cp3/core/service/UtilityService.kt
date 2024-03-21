package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.repository.RetailTransactionRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date

@Service
class UtilityService(
    private val retailTransactionRepository: RetailTransactionRepository
) {

    fun getNow(): LocalDateTime {
        return retailTransactionRepository.getNow() ?: LocalDateTime.now()
    }

    fun formatDate(date: LocalDateTime?, format: String = "MM/dd/yyyy"): String {
        if (date == null) return ""

        return DateTimeFormatter.ofPattern(format).format(date)
    }

    fun formatTime(date: LocalDateTime?, format: String = "HH:mm"): String {
        if (date == null) return ""

        return DateTimeFormatter.ofPattern(format).format(date)
    }

    fun formatCurrency(amount: BigDecimal?, pattern: String = "##,##0.00"): String {
        val symbols = DecimalFormatSymbols()
        val formatter = DecimalFormat(pattern, symbols)

        return formatter.format(amount ?: BigDecimal.ZERO)
    }

    fun formatNumber(number: Int?, length: Int): String {
        var result = "0".repeat(length)
        if (number == null) return result

        return (result + number.toString()).takeLast(length)
    }

    fun formatDuration(duration: Int?): String {
        if (duration == null) return ""

        val hours = duration / 60
        val minutes = duration % 60

        return if (hours > 0) "$hours hr. $minutes min." else "$minutes min."
    }

    fun dateToLocalDateTime(date: Date): LocalDateTime {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
    }

    fun localDateTimeToDate(localDateTime: LocalDateTime): Date {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant())
    }
}