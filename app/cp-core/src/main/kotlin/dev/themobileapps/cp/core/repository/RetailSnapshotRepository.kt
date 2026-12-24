package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.RetailSnapshot
import org.springframework.data.jpa.repository.JpaRepository

interface RetailSnapshotRepository : JpaRepository<RetailSnapshot, Int> {
}