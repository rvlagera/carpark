package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailEntry
import dev.themobileapps.cp3.core.repository.RetailEntryRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class RetailEntryService @Autowired constructor(
    val repository: RetailEntryRepository
) {

    fun save(retailEntry: RetailEntry): RetailEntry {
        return repository.save(retailEntry)
    }
}