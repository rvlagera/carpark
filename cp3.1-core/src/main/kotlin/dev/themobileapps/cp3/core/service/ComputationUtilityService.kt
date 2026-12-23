package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.DayOfWeek
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Service
class ComputationUtilityService {

    fun isWithinPeriod(
        dateTime: LocalDateTime, startDay: DayOfWeek, startTime: String, endDay: DayOfWeek, endTime: String
    ): Boolean {
        var result = false

        val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
        val searchKey = "${dayOfWeek(dateTime)}-${dateTime.format(timeFormat)}"
        val miniPeriods: MutableList<String> = arrayListOf()
        val startDayOrd = startDay.ordinal
        val endDayOrd = endDay.ordinal

        // same start and end day, end time after start time
        if (startDay == endDay && startTime <= endTime) {
            miniPeriods.add("$startDayOrd-$startTime $endDayOrd-$endTime")
        }
        // same start and end day, end time before start time
        else if (startDay == endDay && startTime > endTime) {
            miniPeriods.add("$startDayOrd-$startTime ${DayOfWeek.Saturday.ordinal}-23:59")
            miniPeriods.add("${DayOfWeek.Sunday.ordinal}-00:00 $endDayOrd-$endTime")
        }
        // start day before end day
        else if (startDay < endDay) {
            miniPeriods.add("$startDayOrd-$startTime $endDayOrd-$endTime")
        }
        // end day pass Saturday
        else if (startDayOrd > endDayOrd) {
            miniPeriods.add("$startDayOrd-$startTime ${DayOfWeek.Saturday.ordinal}-23:59")
            miniPeriods.add("${DayOfWeek.Sunday.ordinal}-00:00 $endDayOrd-$endTime")
        }

        for (period in miniPeriods) {
            val (startDayTime, endDayTime) = period.split("""\s+""".toRegex(), limit = 2)
            if (startDayTime <= searchKey && endDayTime >= searchKey) {
                result = true
                break
            }
        }

        return result
    }

    fun dayOfWeek(dateTime: LocalDateTime): Int {
        var result = dateTime.dayOfWeek.value
        if (result == 7) {
            result = 0
        }
        return result
    }

    fun getEndOfPeriod(
        dateTime: LocalDateTime, startDay: DayOfWeek, startTime: String, endDay: DayOfWeek, endTime: String
    ): LocalDateTime {
        val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
        if (!isWithinPeriod(dateTime, startDay, startTime, endDay, endTime)) {
            return dateTime
        }

        val minutesPerDay = 24 * 60
        val startLocalTime = LocalTime.parse(startTime, timeFormat)
        val endLocalTime = LocalTime.parse(endTime, timeFormat)
        val startWeekMinute = startDay.ordinal * minutesPerDay +
                startLocalTime.hour * 60 + startLocalTime.minute
        val endWeekMinute = endDay.ordinal * minutesPerDay +
                endLocalTime.hour * 60 + endLocalTime.minute

        // a window with no gap in the week never closes, so its weekly cutoff must not
        // start a new charge; it runs for a full week from the reference time instead
        val minutesPerWeek = 7 * minutesPerDay
        if ((endWeekMinute + 1) % minutesPerWeek == startWeekMinute) {
            return dateTime.plusMinutes(minutesPerWeek - 1L)
        }

        val currentDay = dayOfWeek(dateTime)
        val currentWeekMinute = currentDay * minutesPerDay +
                dateTime.hour * 60 + dateTime.minute

        val wrapsPastSaturday = startWeekMinute > endWeekMinute
        val daysUntilEnd = if (wrapsPastSaturday && currentWeekMinute >= startWeekMinute) {
            7 - currentDay + endDay.ordinal
        } else {
            endDay.ordinal - currentDay
        }

        return dateTime.toLocalDate()
            .plusDays(daysUntilEnd.toLong())
            .atTime(endLocalTime)
    }

    fun computeDuration(startDayTime: String, endDayTime: String): Int {
        var startMinutes = (startDayTime.substring(0..0).toInt() * 60 * 24) + (startDayTime.substring(2..3)
            .toInt() * 60) + startDayTime.substring(5..6).toInt()
        var endMinutes = (endDayTime.substring(0..0).toInt() * 60 * 24) + (endDayTime.substring(2..3)
            .toInt() * 60) + endDayTime.substring(5..6).toInt()

        return endMinutes - startMinutes
    }

}
