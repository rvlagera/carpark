package dev.themobileapps.cp3.core.model

import java.math.BigDecimal

class ComputedParkingFee(
    var amount: BigDecimal,
    var actualDuration: BigDecimal,
    var chargedDuration: BigDecimal,
    var gracePeriod: Boolean,
    var rateCodes: String
)