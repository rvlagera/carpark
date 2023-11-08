package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.RetailSnapshot
import org.springframework.data.jpa.repository.JpaRepository

interface RetailSnapshotRepository : JpaRepository<RetailSnapshot, Int> {
}