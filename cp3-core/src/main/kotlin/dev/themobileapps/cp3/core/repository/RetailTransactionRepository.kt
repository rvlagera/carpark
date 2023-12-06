package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.model.RetailTransaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface RetailTransactionRepository : JpaRepository<RetailTransaction, Int> {

    @Query("SELECT r FROM RetailTransaction r WHERE r.orNo = :orNo")
    fun findOrNo(@Param("orNo") orNo: Int): RetailTransaction

    fun findFirstByPlateNoAndStatusOrderByIdDesc(plateNo: String, status: RetailTransactionStatus): RetailTransaction

    fun save(retailTransaction: RetailTransaction): RetailTransaction
}