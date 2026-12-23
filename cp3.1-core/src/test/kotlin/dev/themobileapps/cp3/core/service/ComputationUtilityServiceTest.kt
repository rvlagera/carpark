package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.DayOfWeek
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class ComputationUtilityServiceTest {

    private val service = ComputationUtilityService()

    @Test
    fun `weekday filler ends at cutoff instead of adding its full length to entry`() {
        val entry = LocalDateTime.of(2026, 7, 14, 8, 27)

        val result = service.getEndOfPeriod(
            entry,
            DayOfWeek.Tuesday,
            "00:00",
            DayOfWeek.Tuesday,
            "21:59"
        )

        assertEquals(LocalDateTime.of(2026, 7, 14, 21, 59), result)
        assertEquals(LocalDateTime.of(2026, 7, 14, 22, 0), result.plusMinutes(1))
    }

    @Test
    fun `weekend filler ends at the 6pm cutoff`() {
        val entry = LocalDateTime.of(2026, 7, 18, 10, 0)

        val result = service.getEndOfPeriod(
            entry,
            DayOfWeek.Saturday,
            "00:00",
            DayOfWeek.Saturday,
            "17:59"
        )

        assertEquals(LocalDateTime.of(2026, 7, 18, 17, 59), result)
        assertEquals(LocalDateTime.of(2026, 7, 18, 18, 0), result.plusMinutes(1))
    }

    @Test
    fun `wrapped weekly window ends in the following week`() {
        val referenceTime = LocalDateTime.of(2026, 7, 18, 20, 0)

        val result = service.getEndOfPeriod(
            referenceTime,
            DayOfWeek.Saturday,
            "18:00",
            DayOfWeek.Sunday,
            "17:59"
        )

        assertEquals(LocalDateTime.of(2026, 7, 19, 17, 59), result)
    }

    @Test
    fun `whole week window does not end at Saturday midnight`() {
        val referenceTime = LocalDateTime.of(2026, 7, 18, 21, 42)

        val result = service.getEndOfPeriod(
            referenceTime,
            DayOfWeek.Sunday,
            "00:00",
            DayOfWeek.Saturday,
            "23:59"
        )

        assertEquals(referenceTime.plusDays(7), result.plusMinutes(1))
    }

    @Test
    fun `whole week window starting midweek does not end at its weekly cutoff`() {
        val referenceTime = LocalDateTime.of(2026, 7, 15, 7, 30)

        val result = service.getEndOfPeriod(
            referenceTime,
            DayOfWeek.Wednesday,
            "08:00",
            DayOfWeek.Wednesday,
            "07:59"
        )

        assertEquals(referenceTime.plusDays(7), result.plusMinutes(1))
    }

    @Test
    fun `window with a gap in the week still ends at its cutoff`() {
        val result = service.getEndOfPeriod(
            LocalDateTime.of(2026, 7, 18, 21, 42),
            DayOfWeek.Sunday,
            "00:00",
            DayOfWeek.Saturday,
            "23:58"
        )

        assertEquals(LocalDateTime.of(2026, 7, 18, 23, 58), result)
    }
}
