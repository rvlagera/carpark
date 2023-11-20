package dev.themobileapps.cp3.pos.dto

import java.math.BigDecimal

data class OpenShiftDto(
    var proceed: Boolean = false,
    var cashier: String = "",
    var cashFund: BigDecimal = BigDecimal.ZERO
)