package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.model.PaymentType
import java.math.BigDecimal

data class PaymentTypeLineDto(
    var paymentType: PaymentType? = null,
    var description: String,
    var amount: BigDecimal = BigDecimal.ZERO
)
