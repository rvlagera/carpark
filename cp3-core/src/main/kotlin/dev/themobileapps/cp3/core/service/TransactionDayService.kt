package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.model.TransactionDay
import dev.themobileapps.cp3.core.repository.TransactionDayRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.stereotype.Service

@Service
class TransactionDayService @Autowired constructor(
    val repository: TransactionDayRepository
) {

    fun getLastTransactionDay(terminal: Terminal): TransactionDay? {
        return try {
            repository.findFirstByTerminalOrderByOpenedAtDesc(terminal)
        } catch (e: EmptyResultDataAccessException) {
            null
        }

    }

    fun getTransactionDay(transactionDayId: Int): TransactionDay? {
        return repository.findById(transactionDayId).orElse(null)
    }

    fun save(transactionDay: TransactionDay): TransactionDay {
        return repository.save(transactionDay)
    }
}