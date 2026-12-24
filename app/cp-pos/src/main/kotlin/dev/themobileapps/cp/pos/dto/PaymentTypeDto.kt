package dev.themobileapps.cp.pos.dto

class PaymentTypeDto(
    var proceed: Boolean = false,
    var paymentType: String = "",
    var refNo: String = ""
)