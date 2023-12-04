package dev.themobileapps.cp3.core.service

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

}