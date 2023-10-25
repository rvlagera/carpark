package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.RetailEntry
import org.springframework.data.jpa.repository.JpaRepository

interface RetailEntryRepository : JpaRepository<RetailEntry, Int> {
}