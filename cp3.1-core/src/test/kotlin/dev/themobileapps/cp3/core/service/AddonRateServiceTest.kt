package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.DayOfWeek
import dev.themobileapps.cp3.core.model.AddonRate
import dev.themobileapps.cp3.core.model.AddonRateSubsequent
import dev.themobileapps.cp3.core.model.ParkerType
import dev.themobileapps.cp3.core.repository.AddonRateInitialRepository
import dev.themobileapps.cp3.core.repository.AddonRateRepository
import dev.themobileapps.cp3.core.repository.AddonRateSubsequentRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.math.BigDecimal
import java.time.LocalDateTime

class AddonRateServiceTest {

    @Test
    fun `new addon parent resets duration before selecting its tier`() {
        val repository = Mockito.mock(AddonRateRepository::class.java)
        val initialRepository = Mockito.mock(AddonRateInitialRepository::class.java)
        val subsequentRepository = Mockito.mock(AddonRateSubsequentRepository::class.java)
        val service = AddonRateService(
            repository,
            initialRepository,
            subsequentRepository,
            ComputationUtilityService()
        )
        val parkerType = ParkerType().apply { id = 1 }
        val firstRate = addonRate(1, parkerType)
        val nextRate = addonRate(2, parkerType)
        val tier = AddonRateSubsequent().apply {
            addonRate = nextRate
            startsAt = 1
            endsAt = 60
            interval = 60
            amount = BigDecimal("500.00")
            rateCode = "ON"
            minimumParked = 0
        }
        Mockito.`when`(
            repository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, false)
        ).thenReturn(listOf(nextRate))
        Mockito.`when`(subsequentRepository.findAllByAddonRateOrderByStartsAt(nextRate))
            .thenReturn(listOf(tier))

        val result = service.computedAddonRate(
            parkerType,
            LocalDateTime.of(2026, 7, 14, 22, 0),
            false,
            firstRate,
            firstRate,
            180
        )

        assertTrue(result.computed)
        assertEquals(60, result.periodDuration)
        assertEquals(BigDecimal("500.00"), result.amount)
    }

    private fun addonRate(rateId: Int, parkerType: ParkerType): AddonRate {
        return AddonRate().apply {
            id = rateId
            this.parkerType = parkerType
            atEntry = false
            atOnce = false
            startDay = DayOfWeek.Tuesday
            startTime = "22:00"
            endDay = DayOfWeek.Tuesday
            endTime = "23:59"
        }
    }
}
