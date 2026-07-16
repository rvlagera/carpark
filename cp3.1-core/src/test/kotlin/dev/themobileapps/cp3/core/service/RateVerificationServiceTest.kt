package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.RateIssueType
import dev.themobileapps.cp3.core.enums.DayOfWeek
import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.BaseRateInitial
import dev.themobileapps.cp3.core.model.HolidayRate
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
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.time.LocalDateTime

class RateVerificationServiceTest {

    private val parkerTypeService = Mockito.mock(ParkerTypeService::class.java)
    private val baseRateRepository = Mockito.mock(BaseRateRepository::class.java)
    private val addonRateRepository = Mockito.mock(AddonRateRepository::class.java)
    private val holidayRateRepository = Mockito.mock(HolidayRateRepository::class.java)
    private val baseRateInitialRepository = Mockito.mock(BaseRateInitialRepository::class.java)
    private val baseRateSubsequentRepository = Mockito.mock(BaseRateSubsequentRepository::class.java)
    private val addonRateInitialRepository = Mockito.mock(AddonRateInitialRepository::class.java)
    private val addonRateSubsequentRepository = Mockito.mock(AddonRateSubsequentRepository::class.java)
    private val holidayRateInitialRepository = Mockito.mock(HolidayRateInitialRepository::class.java)
    private val holidayRateSubsequentRepository = Mockito.mock(HolidayRateSubsequentRepository::class.java)
    private val service = RateVerificationService(
        parkerTypeService,
        baseRateRepository,
        addonRateRepository,
        holidayRateRepository,
        baseRateInitialRepository,
        baseRateSubsequentRepository,
        addonRateInitialRepository,
        addonRateSubsequentRepository,
        holidayRateInitialRepository,
        holidayRateSubsequentRepository
    )
    private val parkerType = ParkerType().apply {
        id = 1
        code = "CAR"
    }

    init {
        Mockito.`when`(parkerTypeService.getAllParkerType()).thenReturn(listOf(parkerType))
    }

    /** Stubs the regular base windows and, by default, a clean open-ended tier per parent. */
    private fun stubRegularBase(vararg rates: BaseRate) {
        Mockito.`when`(
            baseRateRepository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, false)
        ).thenReturn(rates.toList())
        rates.forEach { stubBaseInitial(it, baseInitialTier(1, 0)) }
    }

    private fun stubBaseInitial(rate: BaseRate, vararg tiers: BaseRateInitial) {
        Mockito.`when`(baseRateInitialRepository.findAllByBaseRateOrderByStartsAt(rate)).thenReturn(tiers.toList())
    }

    private fun baseStatus() = service.verify().first().statuses.first { it.rateType == "Base Rate" }
    private fun addonStatus() = service.verify().first().statuses.first { it.rateType == "Add-on Rate" }
    private fun holidayStatus() = service.verify().first().statuses.first { it.rateType == "Holiday Rate" }

    // ---- schedule axis ----

    @Test
    fun `full week base coverage reports no issues`() {
        stubRegularBase(baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Saturday, "23:59"))

        val base = baseStatus()

        assertTrue(base.configured)
        assertTrue(base.issues.isEmpty(), "expected no issues, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `a schedule gap is reported as missing time`() {
        stubRegularBase(
            baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Monday, "23:59"),
            baseRate(DayOfWeek.Wednesday, "00:00", DayOfWeek.Saturday, "23:59")
        )

        val base = baseStatus()

        assertTrue(base.issues.any { it.type == RateIssueType.MissingTime && it.message.contains("Not covered") },
            "expected a schedule MissingTime issue, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `overlapping windows are reported`() {
        stubRegularBase(
            baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Saturday, "23:59"),
            baseRate(DayOfWeek.Tuesday, "10:00", DayOfWeek.Tuesday, "12:00")
        )

        val base = baseStatus()

        assertTrue(base.issues.any { it.type == RateIssueType.Overlap && it.message.contains("multiple windows") },
            "expected a schedule Overlap issue, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `a window that wraps past Saturday is covered without gaps`() {
        stubRegularBase(
            baseRate(DayOfWeek.Sunday, "06:00", DayOfWeek.Saturday, "17:59"),
            baseRate(DayOfWeek.Saturday, "18:00", DayOfWeek.Sunday, "05:59")
        )

        val base = baseStatus()

        assertTrue(base.issues.isEmpty(), "expected no issues, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `missing base rate is reported as no coverage`() {
        stubRegularBase()

        val base = baseStatus()

        assertFalse(base.configured)
        assertTrue(base.issues.any { it.type == RateIssueType.NoCoverage })
    }

    @Test
    fun `parker type without add-on rates reports no add-on issues`() {
        Mockito.`when`(addonRateRepository.existsByParkerType(parkerType)).thenReturn(false)

        val addon = addonStatus()

        assertFalse(addon.configured)
        assertTrue(addon.issues.isEmpty())
    }

    @Test
    fun `overlapping holidays are reported`() {
        val first = holidayRate(LocalDateTime.of(2026, 12, 24, 0, 0), LocalDateTime.of(2026, 12, 26, 23, 59))
        val second = holidayRate(LocalDateTime.of(2026, 12, 25, 0, 0), LocalDateTime.of(2026, 12, 25, 23, 59))
        Mockito.`when`(holidayRateRepository.findAllByParkerTypeOrderByStartDate(parkerType))
            .thenReturn(listOf(first, second))

        val holiday = holidayStatus()

        assertEquals(1, holiday.issues.count { it.type == RateIssueType.Overlap })
    }

    // ---- duration axis (tier bands) ----

    @Test
    fun `a tier band gap is reported`() {
        val rate = baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Saturday, "23:59")
        stubRegularBase(rate)
        stubBaseInitial(rate, baseInitialTier(1, 60), baseInitialTier(121, 0))

        val base = baseStatus()

        assertTrue(base.issues.any { it.type == RateIssueType.MissingTime && it.message.contains("not priced") },
            "expected a tier gap, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `a missing open-ended tier is reported`() {
        val rate = baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Saturday, "23:59")
        stubRegularBase(rate)
        stubBaseInitial(rate, baseInitialTier(1, 60), baseInitialTier(61, 120))

        val base = baseStatus()

        assertTrue(base.issues.any { it.type == RateIssueType.MissingTime && it.message.contains("open-ended") },
            "expected a missing open-ended tier, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `overlapping tiers are reported`() {
        val rate = baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Saturday, "23:59")
        stubRegularBase(rate)
        stubBaseInitial(rate, baseInitialTier(1, 120), baseInitialTier(61, 0))

        val base = baseStatus()

        assertTrue(base.issues.any { it.type == RateIssueType.Overlap && it.message.contains("more than one tier") },
            "expected a tier overlap, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `contiguous tiers with an open-ended tail report no issues`() {
        val rate = baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Saturday, "23:59")
        stubRegularBase(rate)
        stubBaseInitial(rate, baseInitialTier(1, 60), baseInitialTier(61, 0))

        val base = baseStatus()

        assertTrue(base.issues.isEmpty(), "expected no issues, got ${base.issues.map { it.message }}")
    }

    @Test
    fun `a parent without initial tiers is reported`() {
        val rate = baseRate(DayOfWeek.Sunday, "00:00", DayOfWeek.Saturday, "23:59")
        stubRegularBase(rate)
        stubBaseInitial(rate) // no tiers

        val base = baseStatus()

        assertTrue(base.issues.any { it.type == RateIssueType.NoCoverage && it.message.contains("no initial tiers") },
            "expected a no-initial-tiers issue, got ${base.issues.map { it.message }}")
    }

    private fun baseRate(startDay: DayOfWeek, startTime: String, endDay: DayOfWeek, endTime: String): BaseRate {
        return BaseRate().apply {
            parkerType = this@RateVerificationServiceTest.parkerType
            atEntry = false
            atOnce = false
            this.startDay = startDay
            this.startTime = startTime
            this.endDay = endDay
            this.endTime = endTime
        }
    }

    private fun baseInitialTier(startsAt: Int, endsAt: Int): BaseRateInitial {
        return BaseRateInitial().apply {
            this.startsAt = startsAt
            this.endsAt = endsAt
        }
    }

    private fun holidayRate(start: LocalDateTime, end: LocalDateTime): HolidayRate {
        return HolidayRate().apply {
            parkerType = this@RateVerificationServiceTest.parkerType
            atEntry = false
            atOnce = false
            startDate = start
            endDate = end
        }
    }
}
