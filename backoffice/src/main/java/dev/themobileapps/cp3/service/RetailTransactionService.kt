package dev.themobileapps.cp3.service

import dev.themobileapps.cp3.model.RetailTransaction
import dev.themobileapps.cp3.model.TransactionDay
import dev.themobileapps.cp3.model.TransactionShift
import org.openxava.jpa.XPersistence

object RetailTransactionService {

    fun getAllRetailTransactionByDay(day: TransactionDay): List<RetailTransaction> {
        val em = XPersistence.createManager()

        val query = em.createQuery(
            "SELECT r " +
                    "FROM RetailTransaction r " +
                    "WHERE r.transactionDay = :day ",
            RetailTransaction::class.java
        )
        query.setParameter("day", day)
        val result = query.resultList

        if (em.isOpen) em.close()

        return result
    }

    fun getAllRetailTransactionByShift(shift: TransactionShift): List<RetailTransaction> {
        val em = XPersistence.createManager()

        val query = em.createQuery(
            "SELECT r " +
                    "FROM RetailTransaction r " +
                    "WHERE r.transactionShift = :shift ",
            RetailTransaction::class.java
        )
        query.setParameter("shift", shift)
        val result = query.resultList

        if (em.isOpen) em.close()

        return result
    }

}