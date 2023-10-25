package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.repository.RetailTransactionRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class RetailTransactionService @Autowired constructor(
    val repository: RetailTransactionRepository
) {

    fun save(retailTransaction: RetailTransaction): RetailTransaction {
        return repository.save(retailTransaction)
    }
}