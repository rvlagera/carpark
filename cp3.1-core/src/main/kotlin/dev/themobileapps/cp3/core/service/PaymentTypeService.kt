package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.PaymentType
import dev.themobileapps.cp3.core.repository.PaymentTypeRepository
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class PaymentTypeService(
    private val repository: PaymentTypeRepository
) {

    fun getPaymentType(code: String?): PaymentType? {
        if (code == null) return null

        return try {
            repository.findFirstByCode(code)
        } catch (e: EmptyResultDataAccessException) {
            null
        }
    }

    fun getPaymentType(paymentTypeId: Int?): PaymentType? {
        if (paymentTypeId == null) return null

        return repository.findByIdOrNull(paymentTypeId)
    }

    fun getAllPaymentType(): List<PaymentType> {
        return repository.findAllByOrderByCode()
    }

    fun getAllPaymentTypeByDisplayOrder(): List<PaymentType> {
        return repository.findAllByOrderByDisplayOrder()
    }


}