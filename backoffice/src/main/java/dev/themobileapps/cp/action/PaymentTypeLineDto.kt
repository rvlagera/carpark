package dev.themobileapps.cp.action

import dev.themobileapps.cp.model.PaymentType
import java.math.BigDecimal

data class PaymentTypeLineDto(
    var paymentType: PaymentType? = null,
    var description: String,
    var amount: BigDecimal = BigDecimal.ZERO
)
