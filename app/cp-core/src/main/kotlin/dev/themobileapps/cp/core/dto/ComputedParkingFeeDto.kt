package dev.themobileapps.cp.core.dto

import java.math.BigDecimal

class ComputedParkingFeeDto(
    var amount: BigDecimal,
    var actualDuration: Int,
    var chargedDuration: Int,
    var gracePeriod: Boolean,
    var rateCodes: String
)