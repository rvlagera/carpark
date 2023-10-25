package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.SystemParameter
import org.springframework.data.jpa.repository.JpaRepository

interface SystemParameterRepository : JpaRepository<SystemParameter, Int> {
}