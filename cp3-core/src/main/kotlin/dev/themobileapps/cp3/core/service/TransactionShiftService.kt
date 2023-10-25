package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.TransactionShift
import dev.themobileapps.cp3.core.repository.TransactionShiftRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class TransactionShiftService @Autowired constructor(
    val repository: TransactionShiftRepository
) {

    fun getTransactionShift(transactionShiftId: Int): TransactionShift? {
        return repository.findById(transactionShiftId).orElse(null)
    }

    fun save(transactionShift: TransactionShift): TransactionShift {
        return repository.save(transactionShift)
    }
}