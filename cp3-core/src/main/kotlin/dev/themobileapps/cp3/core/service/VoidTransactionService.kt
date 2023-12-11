package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.TransactionShift
import dev.themobileapps.cp3.core.model.VoidTransaction
import dev.themobileapps.cp3.core.repository.VoidTransactionRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class VoidTransactionService(
    private val repository: VoidTransactionRepository
) {

    fun getVoidTransaction(voidTransactionId: Int?): VoidTransaction? {
        if (voidTransactionId == null) return null

        return repository.findByIdOrNull(voidTransactionId)
    }

    fun getVoidTransactionByRefOrNo(refOrNo: Int?): VoidTransaction? {
        if (refOrNo == null) return null

        return repository.findRefOrNo(refOrNo)
    }

    fun save(voidTransaction: VoidTransaction): VoidTransaction {
        return repository.save(voidTransaction)
    }

    fun getAllByTransactionShift(shift: TransactionShift): List<VoidTransaction> {
        return repository.findAllByTransactionShift(shift)
    }

}