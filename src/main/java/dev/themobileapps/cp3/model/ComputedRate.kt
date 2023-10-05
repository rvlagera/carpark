package dev.themobileapps.cp3.model

import java.math.BigDecimal
import java.util.Date

class ComputedRate(
    computed: Boolean,
    referenceTime: Date,
    amount: BigDecimal,
    rateCode: String,
    period: Any,
    withError: Boolean,
)