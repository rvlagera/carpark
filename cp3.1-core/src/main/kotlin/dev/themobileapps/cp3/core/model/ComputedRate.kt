package dev.themobileapps.cp3.core.model

import java.math.BigDecimal
import java.time.LocalDateTime

class ComputedRate(
    var computed: Boolean,
    var referenceTime: LocalDateTime,
    var amount: BigDecimal,
    var rateCode: String,
    var period: Any?,
    var periodDuration: Int,
    var withError: Boolean,
)