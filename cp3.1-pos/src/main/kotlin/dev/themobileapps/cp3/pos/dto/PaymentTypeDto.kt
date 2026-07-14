package dev.themobileapps.cp3.pos.dto

class PaymentTypeDto(
    var proceed: Boolean = false,
    var paymentType: String = "",
    var refNo: String = ""
)