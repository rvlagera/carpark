package dev.themobileapps.cp.core.dto

import dev.themobileapps.cp.core.model.PaymentType
import java.math.BigDecimal

data class PaymentTypeLineDto(
    var paymentType: PaymentType? = null,
    var description: String,
    var amount: BigDecimal = BigDecimal.ZERO
)
