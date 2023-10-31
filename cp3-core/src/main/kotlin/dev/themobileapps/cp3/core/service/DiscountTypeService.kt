package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.DiscountType
import dev.themobileapps.cp3.core.repository.DiscountTypeRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class DiscountTypeService @Autowired constructor(
    val repository: DiscountTypeRepository
) {

    fun getDiscountType(code: String?): DiscountType? {
        if (code == null) return null

        return try {
            repository.findFirstByCode(code)
        } catch (e: EmptyResultDataAccessException) {
            null
        }
    }

    fun getDiscountType(discountTypeId: Int?): DiscountType? {
        if (discountTypeId == null) return null

        return repository.findByIdOrNull(discountTypeId)
    }
}