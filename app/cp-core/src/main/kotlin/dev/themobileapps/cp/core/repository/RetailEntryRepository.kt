package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.RetailEntry
import org.springframework.data.jpa.repository.JpaRepository

interface RetailEntryRepository : JpaRepository<RetailEntry, Int> {
}