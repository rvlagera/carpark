package dev.themobileapps.cp3.model

import java.math.BigDecimal
import java.time.LocalDateTime

class ComputedRate(
    computed: Boolean,
    referenceTime: LocalDateTime,
    amount: BigDecimal,
    rateCode: String,
    period: Any,
    periodDuration: Int,
    withError: Boolean,
)