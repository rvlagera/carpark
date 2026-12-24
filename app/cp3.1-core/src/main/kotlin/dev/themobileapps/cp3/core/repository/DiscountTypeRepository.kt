package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.DiscountType
import org.springframework.data.jpa.repository.JpaRepository

interface DiscountTypeRepository : JpaRepository<DiscountType, Int> {

    fun findFirstByCode(code: String): DiscountType

}