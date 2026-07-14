package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.model.TransactionDay
import dev.themobileapps.cp3.core.model.TransactionShift
import dev.themobileapps.cp3.core.repository.RetailTransactionRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class RetailTransactionService(
    private val repository: RetailTransactionRepository,
) {

    fun getRetailTransaction(retailTransactionId: Int?): RetailTransaction? {
        if (retailTransactionId == null) return null

        return repository.findByIdOrNull(retailTransactionId)
    }

    fun getRetailTransactionByTerminalAndOrNo(terminal: Terminal?, orNo: Int?): RetailTransaction? {
        if (terminal == null) return null
        if (orNo == null) return null

        return repository.findExitTerminalAndOrNo(terminal, orNo)
    }

    fun getRetailTransactionByPlateNoAndStatus(plateNo: String?, status: RetailTransactionStatus?): RetailTransaction? {
        if (plateNo == null || status == null) return null

        return repository.findFirstByPlateNoAndStatusOrderByIdDesc(plateNo, status)
    }

    fun save(retailTransaction: RetailTransaction): RetailTransaction {
        return repository.save(retailTransaction)
    }

    fun getAllRetailTransactionByShift(shift: TransactionShift): List<RetailTransaction> {
        return repository.findAllByTransactionShift(shift)
    }

    fun getAllRetailTransactionByDay(day: TransactionDay): List<RetailTransaction> {
        return repository.findAllByTransactionDay(day)
    }

}