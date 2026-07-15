package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.HolidayRate
import dev.themobileapps.cp3.core.model.HolidayRateInitial
import dev.themobileapps.cp3.core.model.HolidayRateSubsequent
import dev.themobileapps.cp3.core.model.ParkerType
import dev.themobileapps.cp3.core.repository.HolidayRateInitialRepository
import dev.themobileapps.cp3.core.repository.HolidayRateRepository
import dev.themobileapps.cp3.core.repository.HolidayRateSubsequentRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.math.BigDecimal
import java.time.LocalDateTime

class HolidayRateServiceTest {

    private val repository = Mockito.mock(HolidayRateRepository::class.java)
    private val initialRepository = Mockito.mock(HolidayRateInitialRepository::class.java)
    private val subsequentRepository = Mockito.mock(HolidayRateSubsequentRepository::class.java)
    private val service = HolidayRateService(repository, initialRepository, subsequentRepository)
    private val parkerType = ParkerType().apply { id = 1 }
    private val referenceTime = LocalDateTime.of(2026, 12, 25, 12, 0)

    @Test
    fun `finds holiday whose dates contain the reference time`() {
        val holiday = holidayRate(1)
        Mockito.`when`(
            repository.findAllByParkerTypeAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndAtEntryOrderByStartDate(
                parkerType,
                referenceTime,
                referenceTime,
                false
            )
        ).thenReturn(listOf(holiday))

        val result = service.findRate(parkerType, referenceTime, false)

        assertSame(holiday, result)
    }

    @Test
    fun `returning to first holiday continues with subsequent tiers`() {
        val holiday = holidayRate(1)
        val interveningBaseRate = BaseRate().apply { id = 2 }
        val initialTier = HolidayRateInitial().apply {
            holidayRate = holiday
            startsAt = 1
            endsAt = 60
            interval = 60
            amount = BigDecimal("100.00")
            rateCode = "IN"
            minimumParked = 0
        }
        val subsequentTier = HolidayRateSubsequent().apply {
            holidayRate = holiday
            startsAt = 1
            endsAt = 60
            interval = 60
            amount = BigDecimal("25.00")
            rateCode = "SU"
            minimumParked = 0
        }
        Mockito.`when`(
            repository.findAllByParkerTypeAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndAtEntryOrderByStartDate(
                parkerType,
                referenceTime,
                referenceTime,
                false
            )
        ).thenReturn(listOf(holiday))
        Mockito.`when`(initialRepository.findAllByHolidayRateOrderByStartsAt(holiday))
            .thenReturn(listOf(initialTier))
        Mockito.`when`(subsequentRepository.findAllByHolidayRateOrderByStartsAt(holiday))
            .thenReturn(listOf(subsequentTier))

        val result = service.computedHolidayRate(
            parkerType,
            referenceTime,
            false,
            holiday,
            interveningBaseRate,
            60
        )

        assertTrue(result.computed)
        assertEquals("SU", result.rateCode)
        assertEquals(BigDecimal("25.00"), result.amount)
    }

    private fun holidayRate(rateId: Int): HolidayRate {
        return HolidayRate().apply {
            id = rateId
            parkerType = this@HolidayRateServiceTest.parkerType
            atEntry = false
            atOnce = false
            startDate = LocalDateTime.of(2026, 12, 25, 0, 0)
            endDate = LocalDateTime.of(2026, 12, 25, 23, 59)
        }
    }
}
