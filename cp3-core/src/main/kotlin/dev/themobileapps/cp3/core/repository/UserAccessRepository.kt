package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.UserAccess
import org.springframework.data.jpa.repository.JpaRepository

interface UserAccessRepository : JpaRepository<UserAccess, Int> {
    fun findFirstByUsername(username: String): UserAccess

}