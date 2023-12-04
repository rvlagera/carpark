package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.RetailTransaction
import org.springframework.data.jpa.repository.JpaRepository

interface RetailTransactionRepository : JpaRepository<RetailTransaction, Int> {

    fun findFirstByOrNo(orNo: Int): RetailTransaction

    fun save(retailTransaction: RetailTransaction): RetailTransaction
}