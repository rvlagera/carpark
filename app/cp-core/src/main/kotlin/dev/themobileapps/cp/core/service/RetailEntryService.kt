package dev.themobileapps.cp.core.service

import dev.themobileapps.cp.core.model.RetailEntry
import dev.themobileapps.cp.core.repository.RetailEntryRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class RetailEntryService(
    private val repository: RetailEntryRepository
) {

    fun save(retailEntry: RetailEntry): RetailEntry {
        return repository.save(retailEntry)
    }
}