package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.ComputedParkingFeeDto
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
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.math.BigDecimal
import java.time.LocalDateTime

/** Hourly rate: 15 minutes free, 100 for the first 3 hours, then 30 for every hour or fraction. */
class HourlyRateComputationTest {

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
    private val car = ParkerType().apply {
        id = 1
        code = "CAR"
        gracePeriod = 15
    }

    @BeforeEach
    fun setUp() {
        val rate = BaseRate().apply {
            id = 1
            parkerType = car
            atEntry = false
            atOnce = false
            startDay = DayOfWeek.Sunday
            startTime = "00:00"
            endDay = DayOfWeek.Saturday
            endTime = "23:59"
        }
        `when`(baseRepository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(car, false))
            .thenReturn(listOf(rate))
        `when`(baseInitialRepository.findAllByBaseRateOrderByStartsAt(rate)).thenReturn(
            listOf(
                tier(rate, startsAt = 1, endsAt = 15, interval = 0, amount = "0.00", rateCode = "GP"),
                tier(rate, startsAt = 16, endsAt = 180, interval = 0, amount = "100.00", rateCode = "IN"),
                tier(rate, startsAt = 181, endsAt = 0, interval = 60, amount = "30.00", rateCode = "SU")
            )
        )
    }

    @Test
    fun `seconds after the third hour do not start a fourth hour`() {
        assertAmount("100.00", compute("10:00:00", "13:00:00"))
        assertAmount("100.00", compute("10:00:00", "13:00:20"))
        assertAmount("100.00", compute("10:00:00", "13:00:59.999"))
        assertAmount("100.00", compute("10:00:10", "13:00:50"))
    }

    @Test
    fun `next hour starts at the next minute on the clock`() {
        assertAmount("130.00", compute("10:00:00", "13:01:00"))
        // printed as 10:00 and 13:01
        assertAmount("130.00", compute("10:00:50", "13:01:10"))
        assertAmount("130.00", compute("10:00:00", "14:00:59"))
        assertAmount("160.00", compute("10:00:00", "14:01:00"))
    }

    @Test
    fun `parking duration matches the printed times`() {
        assertEquals(180, compute("10:00:00", "13:00:59").actualDuration)
        assertEquals(181, compute("10:00:50", "13:01:10").actualDuration)
    }

    @Test
    fun `free period keeps counting the actual time`() {
        val free = compute("10:00:50", "10:16:10")
        assertTrue(free.gracePeriod)
        assertAmount("0", free)

        val charged = compute("10:00:50", "10:16:50")
        assertFalse(charged.gracePeriod)
        assertAmount("100.00", charged)
    }

    private fun compute(entry: String, exit: String): ComputedParkingFeeDto {
        return service.computeParkingFee(
            car,
            LocalDateTime.parse("2026-07-14T$entry"),
            LocalDateTime.parse("2026-07-14T$exit")
        )
    }

    private fun assertAmount(expected: String, fee: ComputedParkingFeeDto) {
        assertEquals(0, BigDecimal(expected).compareTo(fee.amount), "expected $expected but was ${fee.amount}")
    }

    private fun tier(
        rate: BaseRate, startsAt: Int, endsAt: Int, interval: Int, amount: String, rateCode: String
    ): BaseRateInitial {
        return BaseRateInitial().apply {
            baseRate = rate
            this.startsAt = startsAt
            this.endsAt = endsAt
            this.interval = interval
            this.amount = BigDecimal(amount)
            this.rateCode = rateCode
            minimumParked = 0
        }
    }
}
