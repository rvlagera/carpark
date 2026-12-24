package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailSnapshot
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.repository.RetailSnapshotRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class RetailSnapshotService(
    private val repository: RetailSnapshotRepository
) {

    fun getRetailSnapshot(retailSnapshotId: Int?): RetailSnapshot? {
        if (retailSnapshotId == null) return null

        return repository.findByIdOrNull(retailSnapshotId)
    }

    fun save(retailSnapshot: RetailSnapshot): RetailSnapshot {
        return repository.save(retailSnapshot)
    }
}