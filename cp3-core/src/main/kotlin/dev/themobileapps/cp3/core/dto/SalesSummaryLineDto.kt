package dev.themobileapps.cp3.core.dto

import dev.themobileapps.cp3.core.model.ParkerType
import java.math.BigDecimal

data class SalesSummaryLineDto(
    var parkerType: ParkerType? = null,
    var description: String,
    var count: Int = 0,
    var amount: BigDecimal = BigDecimal.ZERO
)