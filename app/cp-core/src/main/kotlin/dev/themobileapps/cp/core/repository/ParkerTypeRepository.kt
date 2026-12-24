package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.ParkerType
import org.springframework.data.jpa.repository.JpaRepository

interface ParkerTypeRepository : JpaRepository<ParkerType, Int> {

    fun findFirstByCode(code: String): ParkerType

    fun findAllByOrderByCode(): List<ParkerType>

}