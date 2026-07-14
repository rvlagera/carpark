package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.SystemLog
import org.springframework.data.jpa.repository.JpaRepository

interface SystemLogRepository : JpaRepository<SystemLog, Int> {
}