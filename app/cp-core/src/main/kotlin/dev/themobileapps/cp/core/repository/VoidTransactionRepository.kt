package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.TransactionShift
import dev.themobileapps.cp.core.model.VoidTransaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface VoidTransactionRepository : JpaRepository<VoidTransaction, Int> {

    @Query("SELECT v from VoidTransaction v WHERE v.refOrNo = :refOrNo")
    fun findRefOrNo(@Param("refOrNo")refOrNo: Int): VoidTransaction?

    fun findAllByTransactionShift(shift: TransactionShift): List<VoidTransaction>

}