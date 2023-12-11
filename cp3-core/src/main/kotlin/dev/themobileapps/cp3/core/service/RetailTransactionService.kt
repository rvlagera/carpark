package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.model.RetailTransaction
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

    fun getRetailTransactionByOrNo(orNo: Int?): RetailTransaction? {
        if (orNo == null) return null

        return repository.findOrNo(orNo)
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

}