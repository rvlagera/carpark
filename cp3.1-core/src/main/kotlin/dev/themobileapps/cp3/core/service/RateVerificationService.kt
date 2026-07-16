package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.ParkerTypeRateStatus
import dev.themobileapps.cp3.core.dto.RateCoverageStatus
import dev.themobileapps.cp3.core.dto.RateIssue
import dev.themobileapps.cp3.core.dto.RateIssueType
import dev.themobileapps.cp3.core.enums.DayOfWeek
import dev.themobileapps.cp3.core.model.AddonRate
import dev.themobileapps.cp3.core.model.BaseRate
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
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Static validator for the parking rate configuration. Reports coverage problems
 * that would otherwise only surface at the gate as a [RateComputationException].
 *
 * Two independent axes are checked per parker type:
 *  - Schedule axis (clock time): the regular (non-entry) base and add-on windows must
 *    cover the whole week (Sunday 00:00 - Saturday 23:59) with no gaps or overlaps,
 *    because for the bulk of a stay the engine only searches non-entry rates. Once any
 *    add-on rate exists the add-on pass must be continuous as well.
 *  - Duration axis (length of stay): within each parent, the initial/subsequent tier
 *    rows must price every minute of parking duration - contiguous from 1, no overlaps,
 *    ending in an open-ended tier (endsAt == 0) - or the engine throws once a stay's
 *    accumulated duration lands in an unpriced band.
 */
@Service
class RateVerificationService(
    private val parkerTypeService: ParkerTypeService,
    private val baseRateRepository: BaseRateRepository,
    private val addonRateRepository: AddonRateRepository,
    private val holidayRateRepository: HolidayRateRepository,
    private val baseRateInitialRepository: BaseRateInitialRepository,
    private val baseRateSubsequentRepository: BaseRateSubsequentRepository,
    private val addonRateInitialRepository: AddonRateInitialRepository,
    private val addonRateSubsequentRepository: AddonRateSubsequentRepository,
    private val holidayRateInitialRepository: HolidayRateInitialRepository,
    private val holidayRateSubsequentRepository: HolidayRateSubsequentRepository
) {

    private val minutesPerDay = 24 * 60
    private val minutesPerWeek = 7 * minutesPerDay
    private val dateFormat = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm")

    private class RateWindow(
        val label: String,
        val startDay: DayOfWeek,
        val startTime: String,
        val endDay: DayOfWeek,
        val endTime: String
    )

    private class TierBand(val startsAt: Int, val endsAt: Int)

    fun verify(): List<ParkerTypeRateStatus> {
        return parkerTypeService.getAllParkerType().map { verifyParkerType(it) }
    }

    private fun verifyParkerType(parkerType: ParkerType): ParkerTypeRateStatus {
        return ParkerTypeRateStatus(
            parkerType = parkerType.code ?: "",
            statuses = listOf(
                verifyBase(parkerType),
                verifyAddon(parkerType),
                verifyHoliday(parkerType)
            )
        )
    }

    private fun verifyBase(parkerType: ParkerType): RateCoverageStatus {
        val regular = baseRateRepository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, false)
        val atEntry = baseRateRepository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, true)
        val parents = regular + atEntry
        if (parents.isEmpty()) {
            return RateCoverageStatus(
                "Base Rate", false,
                listOf(RateIssue(RateIssueType.NoCoverage,
                    "No base rate configured; every stay for this parker type will fail."))
            )
        }

        val issues = mutableListOf<RateIssue>()
        if (regular.isEmpty()) {
            issues.add(RateIssue(RateIssueType.NoCoverage,
                "No regular (non-entry) base rate window; base coverage is missing for the whole week."))
        } else {
            issues += weeklyCoverageIssues(regular.map { window(it.description, it.startDay!!, it.startTime!!, it.endDay!!, it.endTime!!) })
        }
        for (parent in parents) {
            val label = windowLabel(parent.description, parent.startDay!!, parent.startTime!!, parent.endDay!!, parent.endTime!!)
            issues += tierIssues(label, baseTierBands(parent, initial = true), baseTierBands(parent, initial = false))
        }
        return RateCoverageStatus("Base Rate", true, issues)
    }

    private fun verifyAddon(parkerType: ParkerType): RateCoverageStatus {
        if (!addonRateRepository.existsByParkerType(parkerType)) {
            // add-ons are optional; nothing to verify when none exist
            return RateCoverageStatus("Add-on Rate", false, emptyList())
        }
        val regular = addonRateRepository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, false)
        val atEntry = addonRateRepository.findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(parkerType, true)
        val parents = regular + atEntry

        val issues = mutableListOf<RateIssue>()
        if (regular.isEmpty()) {
            issues.add(RateIssue(RateIssueType.NoCoverage,
                "Add-on rates exist but there is no regular (non-entry) window; the add-on pass fails for any stay."))
        } else {
            issues += weeklyCoverageIssues(regular.map { window(it.description, it.startDay!!, it.startTime!!, it.endDay!!, it.endTime!!) })
        }
        for (parent in parents) {
            val label = windowLabel(parent.description, parent.startDay!!, parent.startTime!!, parent.endDay!!, parent.endTime!!)
            issues += tierIssues(label, addonTierBands(parent, initial = true), addonTierBands(parent, initial = false))
        }
        return RateCoverageStatus("Add-on Rate", true, issues)
    }

    private fun verifyHoliday(parkerType: ParkerType): RateCoverageStatus {
        val holidays = holidayRateRepository.findAllByParkerTypeOrderByStartDate(parkerType)
        if (holidays.isEmpty()) {
            return RateCoverageStatus("Holiday Rate", false, emptyList())
        }
        val issues = mutableListOf<RateIssue>()
        for (i in holidays.indices) {
            for (j in i + 1 until holidays.size) {
                val a = holidays[i]
                val b = holidays[j]
                if (a.startDate!! <= b.endDate!! && b.startDate!! <= a.endDate!!) {
                    issues.add(RateIssue(RateIssueType.Overlap,
                        "Overlapping holidays: [${format(a.startDate)} - ${format(a.endDate)}] and " +
                                "[${format(b.startDate)} - ${format(b.endDate)}]"))
                }
            }
        }
        for (holiday in holidays) {
            val label = dateLabel(holiday.description, holiday.startDate, holiday.endDate)
            issues += tierIssues(label, holidayTierBands(holiday, initial = true), holidayTierBands(holiday, initial = false))
        }
        return RateCoverageStatus("Holiday Rate", true, issues)
    }

    private fun baseTierBands(parent: BaseRate, initial: Boolean): List<TierBand> {
        return if (initial) {
            baseRateInitialRepository.findAllByBaseRateOrderByStartsAt(parent).map { TierBand(it.startsAt!!, it.endsAt!!) }
        } else {
            baseRateSubsequentRepository.findAllByBaseRateOrderByStartsAt(parent).map { TierBand(it.startsAt!!, it.endsAt!!) }
        }
    }

    private fun addonTierBands(parent: AddonRate, initial: Boolean): List<TierBand> {
        return if (initial) {
            addonRateInitialRepository.findAllByAddonRateOrderByStartsAt(parent).map { TierBand(it.startsAt!!, it.endsAt!!) }
        } else {
            addonRateSubsequentRepository.findAllByAddonRateOrderByStartsAt(parent).map { TierBand(it.startsAt!!, it.endsAt!!) }
        }
    }

    private fun holidayTierBands(parent: HolidayRate, initial: Boolean): List<TierBand> {
        return if (initial) {
            holidayRateInitialRepository.findAllByHolidayRateOrderByStartsAt(parent).map { TierBand(it.startsAt!!, it.endsAt!!) }
        } else {
            holidayRateSubsequentRepository.findAllByHolidayRateOrderByStartsAt(parent).map { TierBand(it.startsAt!!, it.endsAt!!) }
        }
    }

    /**
     * Verifies a parent's duration tiers. The initial table is always used (a stay is
     * always priced by its first parent), so an empty initial table is an error; the
     * subsequent table is only reached after a parent transition, so it is only checked
     * when it is populated.
     */
    private fun tierIssues(label: String, initialBands: List<TierBand>, subsequentBands: List<TierBand>): List<RateIssue> {
        val issues = mutableListOf<RateIssue>()
        if (initialBands.isEmpty()) {
            issues.add(RateIssue(RateIssueType.NoCoverage,
                "$label: no initial tiers configured; a stay priced by this rate cannot be computed"))
        } else {
            issues += bandIssues(initialBands, "$label initial tier")
        }
        if (subsequentBands.isNotEmpty()) {
            issues += bandIssues(subsequentBands, "$label subsequent tier")
        }
        return issues
    }

    /**
     * Reports duration bands that are not priced by any tier (gaps) or priced by more
     * than one tier (overlaps). A tier covers [startsAt, endsAt] minutes of accumulated
     * duration; endsAt == 0 means open-ended.
     */
    private fun bandIssues(bands: List<TierBand>, label: String): List<RateIssue> {
        val issues = mutableListOf<RateIssue>()
        val sorted = bands.sortedBy { it.startsAt }
        var coveredThrough = 0
        var openEnded = false
        for (band in sorted) {
            when {
                openEnded ->
                    issues.add(RateIssue(RateIssueType.Overlap,
                        "$label: a tier starting at ${band.startsAt} min overlaps an earlier open-ended tier"))
                band.startsAt <= coveredThrough -> {
                    val overlapEnd = if (band.endsAt == 0) coveredThrough else minOf(coveredThrough, band.endsAt)
                    issues.add(RateIssue(RateIssueType.Overlap,
                        "$label: parking duration ${band.startsAt}-$overlapEnd min is priced by more than one tier"))
                }
                band.startsAt > coveredThrough + 1 ->
                    issues.add(RateIssue(RateIssueType.MissingTime,
                        "$label: parking duration ${coveredThrough + 1}-${band.startsAt - 1} min is not priced"))
            }
            if (band.endsAt == 0) openEnded = true
            else coveredThrough = maxOf(coveredThrough, band.endsAt)
        }
        if (!openEnded) {
            issues.add(RateIssue(RateIssueType.MissingTime,
                "$label: parking duration beyond $coveredThrough min is not priced (no open-ended tier)"))
        }
        return issues
    }

    /**
     * Marks every minute of the week covered by [windows] and reports uncovered minutes
     * (missing time) and minutes covered by more than one window (overlaps).
     */
    private fun weeklyCoverageIssues(windows: List<RateWindow>): List<RateIssue> {
        val issues = mutableListOf<RateIssue>()
        val coverage = IntArray(minutesPerWeek)
        for (window in windows) {
            val intervals = intervalsOf(window)
            if (intervals == null) {
                issues.add(RateIssue(RateIssueType.NoCoverage,
                    "Invalid time in window '${window.label}': ${window.startTime} - ${window.endTime}"))
                continue
            }
            for (interval in intervals) {
                for (minute in interval) {
                    coverage[minute]++
                }
            }
        }
        for (gap in rangesMatching(coverage) { it == 0 }) {
            issues.add(RateIssue(RateIssueType.MissingTime, "Not covered: ${describeRange(gap)}"))
        }
        for (overlap in rangesMatching(coverage) { it >= 2 }) {
            issues.add(RateIssue(RateIssueType.Overlap, "Covered by multiple windows: ${describeRange(overlap)}"))
        }
        return issues
    }

    /**
     * Maps a weekly window to one or two inclusive week-minute ranges, matching
     * ComputationUtilityService.isWithinPeriod: a window that ends past Saturday wraps
     * into [start..Saturday 23:59] and [Sunday 00:00..end]. Returns null on a bad time.
     */
    private fun intervalsOf(window: RateWindow): List<IntRange>? {
        val startMinute = minuteOfDay(window.startTime) ?: return null
        val endMinute = minuteOfDay(window.endTime) ?: return null
        val startWeekMinute = window.startDay.ordinal * minutesPerDay + startMinute
        val endWeekMinute = window.endDay.ordinal * minutesPerDay + endMinute
        return if (startWeekMinute <= endWeekMinute) {
            listOf(startWeekMinute..endWeekMinute)
        } else {
            listOf(startWeekMinute..(minutesPerWeek - 1), 0..endWeekMinute)
        }
    }

    private fun minuteOfDay(time: String): Int? {
        val parts = time.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour * 60 + minute
    }

    private fun rangesMatching(coverage: IntArray, predicate: (Int) -> Boolean): List<IntRange> {
        val ranges = mutableListOf<IntRange>()
        var start = -1
        for (minute in coverage.indices) {
            if (predicate(coverage[minute])) {
                if (start == -1) start = minute
            } else if (start != -1) {
                ranges.add(start until minute)
                start = -1
            }
        }
        if (start != -1) ranges.add(start until minutesPerWeek)
        return ranges
    }

    private fun window(description: String?, startDay: DayOfWeek, startTime: String, endDay: DayOfWeek, endTime: String): RateWindow {
        return RateWindow(description ?: "rate", startDay, startTime, endDay, endTime)
    }

    private fun windowLabel(description: String?, startDay: DayOfWeek, startTime: String, endDay: DayOfWeek, endTime: String): String {
        val schedule = "${startDay.name} $startTime-${endDay.name} $endTime"
        return if (description.isNullOrBlank()) schedule else "$description ($schedule)"
    }

    private fun dateLabel(description: String?, start: LocalDateTime?, end: LocalDateTime?): String {
        val range = "${format(start)}-${format(end)}"
        return if (description.isNullOrBlank()) range else "$description ($range)"
    }

    private fun describeRange(range: IntRange): String {
        return if (range.first == range.last) describeMinute(range.first)
        else "${describeMinute(range.first)} to ${describeMinute(range.last)}"
    }

    private fun describeMinute(weekMinute: Int): String {
        val day = DayOfWeek.values()[weekMinute / minutesPerDay]
        val minuteOfDay = weekMinute % minutesPerDay
        return "%s %02d:%02d".format(day.name, minuteOfDay / 60, minuteOfDay % 60)
    }

    private fun format(dateTime: LocalDateTime?): String {
        return dateTime?.format(dateFormat) ?: ""
    }

    fun buildReport(statuses: List<ParkerTypeRateStatus>, generatedAt: String, terminal: String): String {
        val thick = "=".repeat(60)
        val thin = "-".repeat(60)
        val report = StringBuilder()
        report.appendLine("PARKING RATE STATUS")
        report.appendLine("Generated : $generatedAt")
        report.appendLine("Terminal  : $terminal")
        report.appendLine()
        report.appendLine("Schedule coverage is checked over the full week (Sunday 00:00 - Saturday")
        report.appendLine("23:59); regular (non-entry) base and add-on windows must cover every minute")
        report.appendLine("with no gaps or overlaps. Duration tiers of each rate must price every")
        report.appendLine("minute of a stay, contiguous from 1 and ending in an open-ended tier.")
        report.appendLine()

        var totalIssues = 0
        var affectedParkerTypes = 0
        for (parkerType in statuses) {
            report.appendLine(thick)
            report.appendLine("Parker Type: ${parkerType.parkerType}")
            report.appendLine(thin)
            if (parkerType.issueCount > 0) affectedParkerTypes++
            totalIssues += parkerType.issueCount
            for (status in parkerType.statuses) {
                when {
                    !status.configured -> report.appendLine("${status.rateType.padEnd(13)}: not configured")
                    status.issues.isEmpty() -> report.appendLine("${status.rateType.padEnd(13)}: OK")
                    else -> {
                        report.appendLine("${status.rateType.padEnd(13)}: ${status.issues.size} issue(s)")
                        for (issue in status.issues) {
                            report.appendLine("  [${issue.type.label}] ${issue.message}")
                        }
                    }
                }
            }
            report.appendLine()
        }

        report.appendLine(thick)
        report.appendLine("SUMMARY: $totalIssues issue(s) across $affectedParkerTypes of ${statuses.size} parker type(s).")
        return report.toString()
    }
}
