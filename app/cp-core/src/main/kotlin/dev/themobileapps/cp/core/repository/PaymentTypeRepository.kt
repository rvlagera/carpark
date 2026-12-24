package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.PaymentType
import org.springframework.data.jpa.repository.JpaRepository

interface PaymentTypeRepository : JpaRepository<PaymentType, Int> {

    fun findFirstByCode(code: String): PaymentType

    fun findAllByOrderByCode(): List<PaymentType>

    fun findAllByOrderByDisplayOrder(): List<PaymentType>

}