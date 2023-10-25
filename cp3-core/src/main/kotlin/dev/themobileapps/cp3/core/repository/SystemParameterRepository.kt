package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.SystemParameter
import dev.themobileapps.cp3.core.model.UserAccess
import org.springframework.data.jpa.repository.JpaRepository

interface SystemParameterRepository : JpaRepository<SystemParameter, Int> {

    fun findFirstByKeyAndAppliesTo(key: String, appliesTo: String): SystemParameter
}