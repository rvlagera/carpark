package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.ParkerType
import dev.themobileapps.cp3.core.repository.ParkerTypeRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class ParkerTypeService(
    private val repository: ParkerTypeRepository
){

    fun getParkerType(code: String?): ParkerType? {
        if (code == null) return null

        return try {
            repository.findFirstByCode(code)
        } catch (e: EmptyResultDataAccessException) {
            null
        }
    }

    fun getParkerType(parkerTypeId: Int?): ParkerType? {
        if (parkerTypeId == null) return null

        return repository.findByIdOrNull(parkerTypeId)
    }

    fun getAllParkerType(): List<ParkerType> {
        return repository.findAllByOrderByCode()
    }

}