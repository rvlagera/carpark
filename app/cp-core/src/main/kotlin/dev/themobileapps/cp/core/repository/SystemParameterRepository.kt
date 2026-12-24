package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.SystemParameter
import dev.themobileapps.cp.core.model.UserAccess
import org.springframework.data.jpa.repository.JpaRepository

interface SystemParameterRepository : JpaRepository<SystemParameter, Int> {

    fun findFirstByKeyAndAppliesTo(key: String, appliesTo: String): SystemParameter
}