package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.ComputedRate
import dev.themobileapps.cp3.core.model.ParkerType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.math.BigDecimal
import java.time.LocalDateTime

class ComputationServiceTest {

    private val holidayRateService = Mockito.mock(HolidayRateService::class.java)
    private val baseRateService = Mockito.mock(BaseRateService::class.java)
    private val addonRateService = Mockito.mock(AddonRateService::class.java)
    private val service = ComputationService(holidayRateService, baseRateService, addonRateService)
    private val parkerType = ParkerType().apply {
        id = 1
        code = "CAR"
        gracePeriod = 0
    }
    private val entry = LocalDateTime.of(2026, 7, 14, 10, 0)
    private val exit = entry.plusHours(1)

    @Test
    fun `holiday tier error fails instead of falling back to base`() {
        Mockito.`when`(
            holidayRateService.computedHolidayRate(parkerType, entry, true, null, null, 0)
        ).thenReturn(computedRate(entry, withError = true))

        assertThrows(RateComputationException::class.java) {
            service.computeParkingFee(parkerType, entry, exit)
        }
    }

    @Test
    fun `missing base coverage fails instead of returning a partial amount`() {
        Mockito.`when`(
            holidayRateService.computedHolidayRate(parkerType, entry, true, null, null, 0)
        ).thenReturn(computedRate(entry))
        Mockito.`when`(
            baseRateService.computedBaseRate(parkerType, entry, true, null, null, 0)
        ).thenReturn(computedRate(entry))

        assertThrows(RateComputationException::class.java) {
            service.computeParkingFee(parkerType, entry, exit)
        }
    }

    @Test
    fun `addon coverage gap fails instead of returning the base amount`() {
        val baseRate = BaseRate().apply { id = 1 }
        stubSingleBaseCharge(baseRate)
        Mockito.`when`(addonRateService.hasRates(parkerType)).thenReturn(true)
        Mockito.`when`(
            addonRateService.computedAddonRate(parkerType, entry, true, null, null, 0)
        ).thenReturn(computedRate(entry))

        assertThrows(RateComputationException::class.java) {
            service.computeParkingFee(parkerType, entry, exit)
        }
    }

    @Test
    fun `parker type without addon parents returns its complete base fee`() {
        val baseRate = BaseRate().apply { id = 1 }
        stubSingleBaseCharge(baseRate)
        Mockito.`when`(addonRateService.hasRates(parkerType)).thenReturn(false)

        val result = service.computeParkingFee(parkerType, entry, exit)

        assertEquals(BigDecimal("60.00"), result.amount)
        assertEquals("B1 ", result.rateCodes)
    }

    @Test
    fun `exit before entry is rejected`() {
        assertThrows(RateComputationException::class.java) {
            service.computeParkingFee(parkerType, entry, entry.minusMinutes(1))
        }
    }

    @Test
    fun `first parent remains in subsequent mode after any transition`() {
        val firstRate = BaseRate().apply { id = 1 }
        val nextRate = BaseRate().apply { id = 2 }

        val afterTransition = service.updateFirstPeriod(firstRate, firstRate, nextRate)
        val afterReturn = service.updateFirstPeriod(afterTransition, nextRate, firstRate)

        assertNotSame(firstRate, afterTransition)
        assertSame(afterTransition, afterReturn)
    }

    private fun stubSingleBaseCharge(baseRate: BaseRate) {
        Mockito.`when`(
            holidayRateService.computedHolidayRate(parkerType, entry, true, null, null, 0)
        ).thenReturn(computedRate(entry))
        Mockito.`when`(
            baseRateService.computedBaseRate(parkerType, entry, true, null, null, 0)
        ).thenReturn(
            computedRate(
                referenceTime = exit,
                computed = true,
                amount = BigDecimal("60.00"),
                rateCode = "B1",
                period = baseRate,
                periodDuration = 60
            )
        )
    }

    private fun computedRate(
        referenceTime: LocalDateTime,
        computed: Boolean = false,
        amount: BigDecimal = BigDecimal.ZERO,
        rateCode: String = "",
        period: Any? = null,
        periodDuration: Int = 0,
        withError: Boolean = false
    ): ComputedRate {
        return ComputedRate(
            computed = computed,
            referenceTime = referenceTime,
            amount = amount,
            rateCode = rateCode,
            period = period,
            periodDuration = periodDuration,
            withError = withError
        )
    }
}
