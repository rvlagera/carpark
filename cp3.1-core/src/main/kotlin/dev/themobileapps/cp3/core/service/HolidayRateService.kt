package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.ComputedAmountDto
import dev.themobileapps.cp3.core.model.ComputedRate
import dev.themobileapps.cp3.core.model.HolidayRate
import dev.themobileapps.cp3.core.model.ParkerType
import dev.themobileapps.cp3.core.repository.HolidayRateInitialRepository
import dev.themobileapps.cp3.core.repository.HolidayRateRepository
import dev.themobileapps.cp3.core.repository.HolidayRateSubsequentRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class HolidayRateService(
    private val repository: HolidayRateRepository,
    private val initialRepository: HolidayRateInitialRepository,
    private val subsequentRepository: HolidayRateSubsequentRepository
) {

    fun computedHolidayRate(
        parkerType: ParkerType,
        referenceTime: LocalDateTime,
        atEntry: Boolean,
        firstPeriod: Any?,
        lastPeriod: Any?,
        periodDuration: Int
    ): ComputedRate {
        val result = ComputedRate(
            computed = false,
            referenceTime = referenceTime,
            amount = BigDecimal.ZERO,
            rateCode = "",
            period = lastPeriod,
            periodDuration = periodDuration,
            withError = false
        )

        val rate = findRate(parkerType, referenceTime, atEntry)
        if (rate != null) {
            val sameAsFirstPeriod = firstPeriod is HolidayRate && firstPeriod.id == rate.id
            val sameAsLastPeriod = lastPeriod is HolidayRate && lastPeriod.id == rate.id
            val initialPeriod = firstPeriod == null ||
                    (sameAsFirstPeriod && (lastPeriod == null || sameAsLastPeriod))
            val currentPeriodDuration = if (sameAsLastPeriod) periodDuration else 0

            val computedAmount = computeAmount(
                rate = rate,
                referenceTime = referenceTime,
                periodDuration = currentPeriodDuration,
                initialPeriod = initialPeriod
            )

            if (computedAmount.computed) {
                result.computed = true
                result.referenceTime = computedAmount.referenceTime
                result.amount = computedAmount.amount
                result.rateCode = computedAmount.rateCode
                result.period = rate
                result.periodDuration = computedAmount.periodDuration
            } else {
                result.withError = true
            }
        }

        return result
    }

    fun findRate(
        parkerType: ParkerType, dateTime: LocalDateTime, atEntry: Boolean
    ): HolidayRate? {
        var result: HolidayRate? = null

        val rates =
            repository
                .findAllByParkerTypeAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndAtEntryOrderByStartDate(
                    parkerType = parkerType,
                    startDate = dateTime,
                    endDate = dateTime,
                    atEntry = atEntry
                )
        for (rate in rates) {
            result = rate
            break;
        }
        if (result == null && atEntry) {
            val ratesNotAtEntry =
                repository
                    .findAllByParkerTypeAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndAtEntryOrderByStartDate(
                        parkerType = parkerType,
                        startDate = dateTime,
                        endDate = dateTime,
                        atEntry = false
                    )
            for (rate in ratesNotAtEntry) {
                result = rate
                break;
            }
        }

        return result
    }

    fun computeAmount(
        rate: HolidayRate, referenceTime: LocalDateTime, periodDuration: Int, initialPeriod: Boolean
    ): ComputedAmountDto {
        val result = ComputedAmountDto(
            computed = false,
            referenceTime = referenceTime,
            amount = BigDecimal.ZERO,
            rateCode = "",
            periodDuration = 0
        )

        if (initialPeriod) {
            val initialRates = initialRepository.findAllByHolidayRateOrderByStartsAt(rate)
            for (initial in initialRates) {
                if (initial.startsAt!! <= periodDuration + 1 && (initial.endsAt == 0 || initial.endsAt!! >= periodDuration + 1)) {
                    if (initial.interval!! > 0) {
                        result.computed = true
                        result.referenceTime = referenceTime.plusMinutes(initial.interval!!.toLong())
                        result.amount = initial.amount!!
                        result.rateCode = initial.rateCode!!
                        result.periodDuration = periodDuration + initial.interval!!
                    } else {
                        if (initial.endsAt!! > 0) {
                            result.computed = true
                            result.referenceTime =
                                referenceTime.plusMinutes((initial.endsAt!! - periodDuration).toLong())
                            result.amount = initial.amount!!
                            result.rateCode = initial.rateCode!!
                            result.periodDuration = initial.endsAt!!
                        } else {
                            result.computed = true
                            result.referenceTime = rate.endDate!!.plusMinutes(1)
                            result.amount = initial.amount!!
                            result.rateCode = initial.rateCode!!
                            result.periodDuration = 0
                        }
                    }
                    break
                }
            }

        } else {
            val subsequentRates = subsequentRepository.findAllByHolidayRateOrderByStartsAt(rate)
            for (subsequent in subsequentRates) {
                if (subsequent.startsAt!! <= periodDuration + 1 && (subsequent.endsAt == 0 || subsequent.endsAt!! >= periodDuration + 1)) {
                    if (subsequent.interval!! > 0) {
                        result.computed = true
                        result.referenceTime = referenceTime.plusMinutes(subsequent.interval!!.toLong())
                        result.amount = subsequent.amount!!
                        result.rateCode = subsequent.rateCode!!
                        result.periodDuration = periodDuration + subsequent.interval!!
                    } else {
                        if (subsequent.endsAt!! > 0) {
                            result.computed = true
                            result.referenceTime =
                                referenceTime.plusMinutes((subsequent.endsAt!! - periodDuration).toLong())
                            result.amount = subsequent.amount!!
                            result.rateCode = subsequent.rateCode!!
                            result.periodDuration = subsequent.endsAt!!
                        } else {
                            result.computed = true
                            result.referenceTime = rate.endDate!!.plusMinutes(1)
                            result.amount = subsequent.amount!!
                            result.rateCode = subsequent.rateCode!!
                            result.periodDuration = 0
                        }
                    }
                    break
                }
            }
        }

        return result
    }
}
