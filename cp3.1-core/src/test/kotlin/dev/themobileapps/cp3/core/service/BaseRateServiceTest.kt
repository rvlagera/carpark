package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.DayOfWeek
import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.BaseRateInitial
import dev.themobileapps.cp3.core.model.BaseRateSubsequent
import dev.themobileapps.cp3.core.model.ParkerType
import dev.themobileapps.cp3.core.repository.BaseRateInitialRepository
import dev.themobileapps.cp3.core.repository.BaseRateRepository
import dev.themobileapps.cp3.core.repository.BaseRateSubsequentRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.math.BigDecimal
import java.time.LocalDateTime

class BaseRateServiceTest {

    private val repository = Mockito.mock(BaseRateRepository::class.java)
    private val initialRepository = Mockito.mock(BaseRateInitialRepository::class.java)
    private val subsequentRepository = Mockito.mock(BaseRateSubsequentRepository::class.java)
    private val service = BaseRateService(
        repository,
        initialRepository,
        subsequentRepository,
        ComputationUtilityService()
    )
    private val parkerType = ParkerType().apply { id = 1 }
    private val referenceTime = LocalDateTime.of(2026, 7, 14, 12, 0)

    @Test
    fun `new parent resets duration before selecting its tier`() {
        val firstRate = baseRate(1)
        val nextRate = baseRate(2)
        val tier = subsequentTier(nextRate, amount = "20.00")
        Mockito.`when`(
            repository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, false)
        ).thenReturn(listOf(nextRate))
        Mockito.`when`(subsequentRepository.findAllByBaseRateOrderByStartsAt(nextRate))
            .thenReturn(listOf(tier))

        val result = service.computedBaseRate(
            parkerType,
            referenceTime,
            false,
            firstRate,
            firstRate,
            180
        )

        assertTrue(result.computed)
        assertEquals(60, result.periodDuration)
        assertEquals(BigDecimal("20.00"), result.amount)
    }

    @Test
    fun `returning to first parent continues with subsequent tiers`() {
        val firstRate = baseRate(1)
        val interveningRate = baseRate(2)
        val initialTier = BaseRateInitial().apply {
            baseRate = firstRate
            startsAt = 1
            endsAt = 60
            interval = 60
            amount = BigDecimal("100.00")
            rateCode = "IN"
            minimumParked = 0
        }
        val subsequentTier = subsequentTier(firstRate, amount = "20.00")
        Mockito.`when`(
            repository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, false)
        ).thenReturn(listOf(firstRate))
        Mockito.`when`(initialRepository.findAllByBaseRateOrderByStartsAt(firstRate))
            .thenReturn(listOf(initialTier))
        Mockito.`when`(subsequentRepository.findAllByBaseRateOrderByStartsAt(firstRate))
            .thenReturn(listOf(subsequentTier))

        val result = service.computedBaseRate(
            parkerType,
            referenceTime,
            false,
            firstRate,
            interveningRate,
            60
        )

        assertTrue(result.computed)
        assertEquals("SU", result.rateCode)
        assertEquals(BigDecimal("20.00"), result.amount)
    }

    private fun baseRate(rateId: Int): BaseRate {
        return BaseRate().apply {
            id = rateId
            parkerType = this@BaseRateServiceTest.parkerType
            atEntry = false
            atOnce = false
            startDay = DayOfWeek.Sunday
            startTime = "00:00"
            endDay = DayOfWeek.Saturday
            endTime = "23:59"
        }
    }

    private fun subsequentTier(rate: BaseRate, amount: String): BaseRateSubsequent {
        return BaseRateSubsequent().apply {
            baseRate = rate
            startsAt = 1
            endsAt = 60
            interval = 60
            this.amount = BigDecimal(amount)
            rateCode = "SU"
            minimumParked = 0
        }
    }
}
