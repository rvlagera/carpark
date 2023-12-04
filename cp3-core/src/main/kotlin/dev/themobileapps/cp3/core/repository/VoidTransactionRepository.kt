package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.VoidTransaction
import org.springframework.data.jpa.repository.JpaRepository

interface VoidTransactionRepository : JpaRepository<VoidTransaction, Int> {

    fun findFirstByRefOrNo(refOrNo: Int): VoidTransaction

}