package dev.themobileapps.cp3.pos.dto

import java.math.BigDecimal

data class NameAddressDto(
    var proceed: Boolean = false,
    var name: String = "",
    var address: String = "",
    var tinNo: String = "",
    var businessStyle: String = ""
)