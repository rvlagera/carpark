package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.UserAccess
import dev.themobileapps.cp3.core.repository.UserAccessRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class UserAccessService @Autowired constructor(
    val repository: UserAccessRepository
) {

    fun getUserAccess(username: String?): UserAccess? {
        if (username == null) return null

        return try {
            repository.findFirstByUsername(username)
        } catch (e: EmptyResultDataAccessException) {
            null
        }
    }

    fun getUserAccess(userAccessId: Int?): UserAccess? {
        if (userAccessId == null) return null

        return repository.findByIdOrNull(userAccessId)
    }

}