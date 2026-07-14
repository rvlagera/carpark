package dev.themobileapps.cp3.action

import java.math.BigDecimal

data class ParkerTypeLineDto(
    var code: String,
    var description: String,
    var count: Int,
    var amount: BigDecimal = BigDecimal.ZERO
)
