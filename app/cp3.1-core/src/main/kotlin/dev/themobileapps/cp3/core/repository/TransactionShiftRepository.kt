package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.TransactionShift
import org.springframework.data.jpa.repository.JpaRepository

interface TransactionShiftRepository : JpaRepository<TransactionShift, Int> {
}