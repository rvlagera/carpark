package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.Terminal
import dev.themobileapps.cp.core.model.TransactionDay
import org.springframework.data.jpa.repository.JpaRepository

interface TransactionDayRepository : JpaRepository<TransactionDay, Int> {

    fun findFirstByTerminalOrderByOpenedAtDesc(terminal: Terminal): TransactionDay

    fun findFirst2ByTerminalOrderByOpenedAtDesc(terminal: Terminal): List<TransactionDay>

}