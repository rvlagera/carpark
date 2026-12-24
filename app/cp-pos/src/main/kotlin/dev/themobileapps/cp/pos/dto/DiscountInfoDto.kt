package dev.themobileapps.cp.pos.dto

data class DiscountInfoDto(
    var proceed: Boolean = false,
    var discountType: String = "",
    var discountName: String = "",
    var discountNo: String = ""
)