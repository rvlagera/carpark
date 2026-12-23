package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.DayOfWeek
import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.BaseRateInitial
import dev.themobileapps.cp3.core.model.ParkerType
import dev.themobileapps.cp3.core.repository.AddonRateInitialRepository
import dev.themobileapps.cp3.core.repository.AddonRateRepository
import dev.themobileapps.cp3.core.repository.AddonRateSubsequentRepository
import dev.themobileapps.cp3.core.repository.BaseRateInitialRepository
import dev.themobileapps.cp3.core.repository.BaseRateRepository
import dev.themobileapps.cp3.core.repository.BaseRateSubsequentRepository
import dev.themobileapps.cp3.core.repository.HolidayRateInitialRepository
import dev.themobileapps.cp3.core.repository.HolidayRateRepository
import dev.themobileapps.cp3.core.repository.HolidayRateSubsequentRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.math.BigDecimal
import java.time.LocalDateTime

/** A flat rate that applies all week, such as FIX 150, computed through the full rate engine. */
class FlatRateComputationTest {

    private val utilityService = ComputationUtilityService()
    private val baseRepository = mock(BaseRateRepository::class.java)
    private val baseInitialRepository = mock(BaseRateInitialRepository::class.java)
    private val service = ComputationService(
        HolidayRateService(
            mock(HolidayRateRepository::class.java),
            mock(HolidayRateInitialRepository::class.java),
            mock(HolidayRateSubsequentRepository::class.java)
        ),
        BaseRateService(
            baseRepository,
            baseInitialRepository,
            mock(BaseRateSubsequentRepository::class.java),
            utilityService
        ),
        AddonRateService(
            mock(AddonRateRepository::class.java),
            mock(AddonRateInitialRepository::class.java),
            mock(AddonRateSubsequentRepository::class.java),
            utilityService
        )
    )
    private val flatParker = ParkerType().apply {
        id = 10
        code = "FIX 150"
        gracePeriod = 15
    }

    @BeforeEach
    fun setUp() {
        val rate = BaseRate().apply {
            id = 11
            parkerType = flatParker
            atEntry = false
            atOnce = false
            startDay = DayOfWeek.Sunday
            startTime = "00:00"
            endDay = DayOfWeek.Saturday
            endTime = "23:59"
        }
        `when`(baseRepository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(flatParker, false))
            .thenReturn(listOf(rate))
        `when`(baseInitialRepository.findAllByBaseRateOrderByStartsAt(rate)).thenReturn(
            listOf(
                tier(rate, startsAt = 1, endsAt = 15, amount = "0.00", rateCode = "GP"),
                tier(rate, startsAt = 16, endsAt = 0, amount = "150.00", rateCode = "FI")
            )
        )
    }

    @Test
    fun `stay within the week is charged once`() {
        assertFee("150.00", entry = LocalDateTime.of(2026, 7, 14, 10, 0), hours = 5)
    }

    @Test
    fun `stay crossing Saturday midnight is charged once`() {
        assertFee("150.00", entry = LocalDateTime.of(2026, 7, 18, 21, 27), hours = 5)
    }

    @Test
    fun `stay entered just before Saturday midnight is charged once`() {
        assertFee("150.00", entry = LocalDateTime.of(2026, 7, 18, 23, 50), hours = 3)
    }

    @Test
    fun `stay longer than a week is charged again`() {
        assertFee("300.00", entry = LocalDateTime.of(2026, 7, 14, 10, 0), hours = 8 * 24)
    }

    private fun assertFee(expected: String, entry: LocalDateTime, hours: Long) {
        val result = service.computeParkingFee(flatParker, entry, entry.plusHours(hours))

        assertEquals(BigDecimal(expected), result.amount)
    }

    private fun tier(
        rate: BaseRate, startsAt: Int, endsAt: Int, amount: String, rateCode: String
    ): BaseRateInitial {
        return BaseRateInitial().apply {
            baseRate = rate
            this.startsAt = startsAt
            this.endsAt = endsAt
            interval = 0
            this.amount = BigDecimal(amount)
            this.rateCode = rateCode
            minimumParked = 0
        }
    }
}
