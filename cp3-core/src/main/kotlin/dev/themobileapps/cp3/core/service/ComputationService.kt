package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.ComputedParkingFeeDto
import dev.themobileapps.cp3.core.model.ComputedRate
import dev.themobileapps.cp3.core.model.ParkerType
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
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
        val result = ComputedParkingFeeDto(
            amount = BigDecimal.ZERO,
            actualDuration = BigDecimal.ZERO,
            chargedDuration = BigDecimal.ZERO,
            gracePeriod = false,
            rateCodes = ""
        )

        // check if within grace period
        if (parkerType.gracePeriod!! >= ChronoUnit.MINUTES.between(timeOfEntry, timeOfExit)) {
            result.gracePeriod = true
            result.rateCodes = "GP"
            return result
        }

        var amount = BigDecimal.ZERO

        // base rate and holiday rate
        var rateCodes = ""
        var atEntry = true
        var referenceTime = timeOfEntry
        var firstPeriod: Any? = null
        var lastPeriod: Any? = null
        var periodDuration = 0

        var computedRate: ComputedRate
        while (referenceTime.isBefore(timeOfExit)) {
            // holiday rate
            computedRate = holidayRateService.computedHolidayRate(
                parkerType = parkerType,
                referenceTime = referenceTime,
                atEntry = atEntry,
                firstPeriod = firstPeriod,
                lastPeriod = lastPeriod,
                periodDuration = periodDuration
            )
            if (computedRate.computed) {
                if (computedRate.withError) {
                    println(
                        "Cannot compute holiday rate - Parker Type: ${parkerType.code}; " +
                                "Reference Time: $referenceTime"
                    )
                    break;
                }
                amount += computedRate.amount
                referenceTime = computedRate.referenceTime
                if (atEntry) {
                    atEntry = false
                    firstPeriod = computedRate.period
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
            if (computedRate.computed) {
                if (computedRate.withError) {
                    println(
                        "Cannot compute base rate - Parker Type: ${parkerType.code}; " +
                                "Reference Time: $referenceTime"
                    )
                    break;
                }
                amount += computedRate.amount
                referenceTime = computedRate.referenceTime
                if (atEntry) {
                    atEntry = false
                    firstPeriod = computedRate.period
                }
                rateCodes += computedRate.rateCode + " "
                lastPeriod = computedRate.period
                periodDuration = computedRate.periodDuration
                continue
            }
            println(
                "Cannot compute - Parker Type: ${parkerType.code}; " +
                        "Reference Time: $referenceTime"
            )
            break
        }

        // update result
        var actualDuration = BigDecimal(ChronoUnit.MINUTES.between(timeOfEntry, timeOfExit) / 60.0)
        actualDuration = actualDuration.setScale(2, RoundingMode.HALF_UP)
        result.chargedDuration = actualDuration
        var chargedDuration = BigDecimal(ChronoUnit.MINUTES.between(timeOfEntry, referenceTime) / 60.0)
        chargedDuration = chargedDuration.setScale(2, RoundingMode.HALF_UP)
        result.chargedDuration = chargedDuration

        // add-on rate
        atEntry = true
        referenceTime = timeOfEntry
        firstPeriod = null
        lastPeriod = null
        periodDuration = 0

        while (referenceTime.isBefore(timeOfExit)) {
            // add-on rate
            computedRate = addonRateService.computedAddonRate(
                parkerType = parkerType,
                referenceTime = referenceTime,
                atEntry = atEntry,
                firstPeriod = firstPeriod,
                lastPeriod = lastPeriod,
                periodDuration = periodDuration
            )
            if (computedRate.computed) {
                if (computedRate.withError) {
                    println(
                        "Cannot compute add-on rate - Parker Type: ${parkerType.code}; " +
                                "Reference Time: $referenceTime"
                    )
                    break;
                }
                amount += computedRate.amount
                referenceTime = computedRate.referenceTime
                if (atEntry) {
                    atEntry = false
                    firstPeriod = computedRate.period
                }
                rateCodes += computedRate.rateCode + " "
                lastPeriod = computedRate.period
                periodDuration = computedRate.periodDuration
                continue
            }
            println(
                "Cannot compute add-on - Parker Type: ${parkerType.code}; " +
                        "Reference Time: $referenceTime"
            )
            break
        }

        result.amount = amount
        result.rateCodes = rateCodes
        return result
    }
}