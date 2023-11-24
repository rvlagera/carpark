package dev.themobileapps.cp3.core.dto

import java.math.BigDecimal

class ComputedParkingFeeDto(
    var amount: BigDecimal,
    var actualDuration: Int,
    var chargedDuration: Int,
    var gracePeriod: Boolean,
    var rateCodes: String
)