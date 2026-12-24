package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.SystemLog
import org.springframework.data.jpa.repository.JpaRepository

interface SystemLogRepository : JpaRepository<SystemLog, Int> {
}