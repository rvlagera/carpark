package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.AddonRate
import dev.themobileapps.cp3.core.dto.ComputedAmountDto
import dev.themobileapps.cp3.core.model.ComputedRate
import dev.themobileapps.cp3.core.model.ParkerType
import dev.themobileapps.cp3.core.repository.AddonRateInitialRepository
import dev.themobileapps.cp3.core.repository.AddonRateRepository
import dev.themobileapps.cp3.core.repository.AddonRateSubsequentRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class AddonRateService(
    private val repository: AddonRateRepository,
    private val initialRepository: AddonRateInitialRepository,
    private val subsequentRepository: AddonRateSubsequentRepository,
    private val computationUtilityService: ComputationUtilityService
) {

    fun computedAddonRate(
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

        val rate = findRate(
            parkerType = parkerType, dateTime = referenceTime, atEntry = atEntry
        )
        if (rate != null) {
            // check if initial or subsequent
            var initialPeriod = false
            if (firstPeriod == null) {
                initialPeriod = true
            } else if (firstPeriod is AddonRate) {
                if (firstPeriod.id == rate.id) {
                    initialPeriod = true
                }
            }

            // check if same as last period, use period duration
            var computedAmount: ComputedAmountDto? = null
            var computed = false
            if (lastPeriod != null && lastPeriod is AddonRate) {
                if (lastPeriod.id == rate.id) {
                    computedAmount = computeAmount(
                        rate = rate,
                        referenceTime = referenceTime,
                        periodDuration = periodDuration,
                        initialPeriod = initialPeriod
                    )
                    computed = true
                }
            }

            // new period, set period duration to zero
            if (!computed) {
                computedAmount = computeAmount(
                    rate = rate,
                    referenceTime = referenceTime,
                    periodDuration = periodDuration,
                    initialPeriod = initialPeriod
                )
            }
            if (computedAmount != null) {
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
            } else {
                result.withError = true
            }
        }

        return result
    }

    fun findRate(parkerType: ParkerType, dateTime: LocalDateTime, atEntry: Boolean): AddonRate? {
        var result: AddonRate? = null

        val rates = repository
            .findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(
                parkerType = parkerType,
                atEntry = atEntry
            )
        for (rate in rates) {
            if (computationUtilityService.isWithinPeriod(
                    dateTime = dateTime,
                    startDay = rate.startDay!!,
                    startTime = rate.startTime!!,
                    endDay = rate.endDay!!,
                    endTime = rate.endTime!!
                )
            ) {
                result = rate
                break
            }
        }
        if (result == null && atEntry) {
            val ratesNotAtEntry = repository
                .findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(
                    parkerType = parkerType,
                    atEntry = false
                )
            for (rate in ratesNotAtEntry) {
                if (computationUtilityService.isWithinPeriod(
                        dateTime = dateTime,
                        startDay = rate.startDay!!,
                        startTime = rate.startTime!!,
                        endDay = rate.endDay!!,
                        endTime = rate.endTime!!
                    )
                ) {
                    result = rate
                    break
                }
            }
        }

        return result
    }

    fun computeAmount(
        rate: AddonRate, referenceTime: LocalDateTime, periodDuration: Int, initialPeriod: Boolean
    ): ComputedAmountDto {
        val result = ComputedAmountDto(
            computed = false,
            referenceTime = referenceTime,
            amount = BigDecimal.ZERO,
            rateCode = "",
            periodDuration = 0
        )

        if (initialPeriod) {
            val initialRates = initialRepository.findAllByAddonRateOrderByStartsAt(rate)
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
                            val endOfPeriod = computationUtilityService.getEndOfPeriod(
                                dateTime = referenceTime,
                                startDay = rate.startDay!!,
                                startTime = rate.startTime!!,
                                endDay = rate.endDay!!,
                                endTime = rate.endTime!!
                            )
                            result.computed = true
                            result.referenceTime = endOfPeriod.plusMinutes(1)
                            result.amount = initial.amount!!
                            result.rateCode = initial.rateCode!!
                            result.periodDuration = 0
                        }
                    }
                    break
                }
            }

        } else {
            val subsequentRates = subsequentRepository.findAllByAddonRateOrderByStartsAt(rate)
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
                            val endOfPeriod = computationUtilityService.getEndOfPeriod(
                                dateTime = referenceTime,
                                startDay = rate.startDay!!,
                                startTime = rate.startTime!!,
                                endDay = rate.endDay!!,
                                endTime = rate.endTime!!
                            )
                            result.computed = true
                            result.referenceTime = endOfPeriod.plusMinutes(1)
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
