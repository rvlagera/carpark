package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.UserAccess
import org.springframework.data.jpa.repository.JpaRepository

interface UserAccessRepository : JpaRepository<UserAccess, Int> {
    fun findFirstByUsername(username: String): UserAccess

}