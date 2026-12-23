package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.ComputedParkingFeeDto
import dev.themobileapps.cp3.core.model.AddonRate
import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.ComputedRate
import dev.themobileapps.cp3.core.model.HolidayRate
import dev.themobileapps.cp3.core.model.ParkerType
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Service
class ComputationService(
    private val holidayRateService: HolidayRateService,
    private val baseRateService: BaseRateService,
    private val addonRateService: AddonRateService
) {

    fun computeParkingFee(
        parkerType: ParkerType,
        timeOfEntry: LocalDateTime,
        timeOfExit: LocalDateTime
    ): ComputedParkingFeeDto {
        if (timeOfExit.isBefore(timeOfEntry)) {
            throw RateComputationException("Exit time must not be before entry time")
        }

        val result = ComputedParkingFeeDto(
            amount = BigDecimal.ZERO,
            actualDuration = 0,
            chargedDuration = 0,
            gracePeriod = false,
            rateCodes = ""
        )

        // check if within grace period
        if (parkerType.gracePeriod!! >= ChronoUnit.MINUTES.between(timeOfEntry, timeOfExit)) {
            result.gracePeriod = true
            result.rateCodes = "GP"
            return result
        }

        // charge by the minutes shown on the ticket and receipt, so that a few seconds
        // over do not start another hour; the grace period above still uses the actual time
        val entryTime = timeOfEntry.truncatedTo(ChronoUnit.MINUTES)
        val exitTime = timeOfExit.truncatedTo(ChronoUnit.MINUTES)

        var amount = BigDecimal.ZERO

        // base rate and holiday rate
        var rateCodes = ""
        var atEntry = true
        var referenceTime = entryTime
        var firstPeriod: Any? = null
        var lastPeriod: Any? = null
        var periodDuration = 0

        var computedRate: ComputedRate
        while (referenceTime.isBefore(exitTime)) {
            // holiday rate
            computedRate = holidayRateService.computedHolidayRate(
                parkerType = parkerType,
                referenceTime = referenceTime,
                atEntry = atEntry,
                firstPeriod = firstPeriod,
                lastPeriod = lastPeriod,
                periodDuration = periodDuration
            )
            if (computedRate.withError) {
                computationError("holiday", parkerType, referenceTime)
            }
            if (computedRate.computed) {
                amount += computedRate.amount
                referenceTime = computedRate.referenceTime
                if (atEntry) {
                    atEntry = false
                    firstPeriod = computedRate.period
                } else {
                    firstPeriod = updateFirstPeriod(firstPeriod, lastPeriod, computedRate.period)
                }
                rateCodes += computedRate.rateCode + " "
                lastPeriod = computedRate.period
                periodDuration = computedRate.periodDuration
                continue
            }

            // base rate
            computedRate = baseRateService.computedBaseRate(
                parkerType = parkerType,
                referenceTime = referenceTime,
                atEntry = atEntry,
                firstPeriod = firstPeriod,
                lastPeriod = lastPeriod,
                periodDuration = periodDuration
            )
            if (computedRate.withError) {
                computationError("base", parkerType, referenceTime)
            }
            if (computedRate.computed) {
                amount += computedRate.amount
                referenceTime = computedRate.referenceTime
                if (atEntry) {
                    atEntry = false
                    firstPeriod = computedRate.period
                } else {
                    firstPeriod = updateFirstPeriod(firstPeriod, lastPeriod, computedRate.period)
                }
                rateCodes += computedRate.rateCode + " "
                lastPeriod = computedRate.period
                periodDuration = computedRate.periodDuration
                continue
            }
            computationError("base", parkerType, referenceTime)
        }

        // update result
        var actualDuration = ChronoUnit.MINUTES.between(entryTime, exitTime)
        result.actualDuration = actualDuration.toInt()
        var chargedDuration = ChronoUnit.MINUTES.between(entryTime, referenceTime)
        result.chargedDuration = chargedDuration.toInt()

        // add-on rate
        atEntry = true
        referenceTime = entryTime
        firstPeriod = null
        lastPeriod = null
        periodDuration = 0
        val hasAddonRates = addonRateService.hasRates(parkerType)

        while (hasAddonRates && referenceTime.isBefore(exitTime)) {
            // add-on rate
            computedRate = addonRateService.computedAddonRate(
                parkerType = parkerType,
                referenceTime = referenceTime,
                atEntry = atEntry,
                firstPeriod = firstPeriod,
                lastPeriod = lastPeriod,
                periodDuration = periodDuration
            )
            if (computedRate.withError) {
                computationError("add-on", parkerType, referenceTime)
            }
            if (computedRate.computed) {
                amount += computedRate.amount
                referenceTime = computedRate.referenceTime
                if (atEntry) {
                    atEntry = false
                    firstPeriod = computedRate.period
                } else {
                    firstPeriod = updateFirstPeriod(firstPeriod, lastPeriod, computedRate.period)
                }
                rateCodes += computedRate.rateCode + " "
                lastPeriod = computedRate.period
                periodDuration = computedRate.periodDuration
                continue
            }
            computationError("add-on", parkerType, referenceTime)
        }

        result.amount = amount
        result.rateCodes = rateCodes
        return result
    }

    private fun computationError(
        phase: String,
        parkerType: ParkerType,
        referenceTime: LocalDateTime
    ): Nothing {
        throw RateComputationException(
            "Cannot compute $phase rate for parker type ${parkerType.code} at $referenceTime"
        )
    }

    internal fun updateFirstPeriod(firstPeriod: Any?, lastPeriod: Any?, currentPeriod: Any?): Any? {
        if (firstPeriod == null || firstPeriod === SubsequentPeriod || lastPeriod == null) {
            return firstPeriod
        }
        return if (samePeriod(lastPeriod, currentPeriod)) firstPeriod else SubsequentPeriod
    }

    private fun samePeriod(left: Any?, right: Any?): Boolean {
        return when {
            left is BaseRate && right is BaseRate -> left.id == right.id
            left is HolidayRate && right is HolidayRate -> left.id == right.id
            left is AddonRate && right is AddonRate -> left.id == right.id
            else -> false
        }
    }

    private object SubsequentPeriod
}
