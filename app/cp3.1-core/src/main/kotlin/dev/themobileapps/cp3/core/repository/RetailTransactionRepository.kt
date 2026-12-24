package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.model.TransactionDay
import dev.themobileapps.cp3.core.model.TransactionShift
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface RetailTransactionRepository : JpaRepository<RetailTransaction, Int> {

    @Query("SELECT r FROM RetailTransaction r WHERE r.orNo = :orNo")
    fun findOrNo(@Param("orNo") orNo: Int): RetailTransaction

    @Query("SELECT r FROM RetailTransaction r WHERE r.paymentTerminal = :terminal AND r.orNo = :orNo")
    fun findExitTerminalAndOrNo(@Param("terminal") terminal: Terminal, @Param("orNo") orNo: Int): RetailTransaction?

    fun findFirstByPlateNoAndStatusOrderByIdDesc(plateNo: String, status: RetailTransactionStatus): RetailTransaction?

    fun findAllByTransactionShift(shift: TransactionShift): List<RetailTransaction>

    fun findAllByTransactionDay(day: TransactionDay): List<RetailTransaction>

//    fun save(retailTransaction: RetailTransaction): RetailTransaction

    @Query(value = "SELECT LOCALTIMESTAMP", nativeQuery = true)
    fun getNow(): LocalDateTime?
}