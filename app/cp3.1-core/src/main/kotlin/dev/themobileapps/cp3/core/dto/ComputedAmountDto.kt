package dev.themobileapps.cp3.core.dto

import java.math.BigDecimal
import java.time.LocalDateTime

class ComputedAmountDto(
    var computed: Boolean,
    var referenceTime: LocalDateTime,
    var amount: BigDecimal,
    var rateCode: String,
    var periodDuration: Int
) {
}