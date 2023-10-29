package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.UserAccess
import dev.themobileapps.cp3.core.repository.SystemParameterRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.stereotype.Service

@Service
class SystemParameterService @Autowired constructor(
    val repository: SystemParameterRepository
){

    fun getParameterValue(key: String): String? {
        return getParameterValue(key, null)
    }

    fun getParameterValue(key: String, user: UserAccess?): String? {
        var result: String? = null

        if (user != null) {
            var systemParameter = try {
                repository.findFirstByKeyAndAppliesTo(key, user.username!!)
            } catch (e: EmptyResultDataAccessException) {
                null
            }
            if (systemParameter != null) {
                result = systemParameter.value
            } else {
                systemParameter = try {
                    repository.findFirstByKeyAndAppliesTo(key, "*")
                } catch (e: EmptyResultDataAccessException) {
                    null
                }
                if (systemParameter != null) {
                    result = systemParameter.value
                }
            }
        }

        return result
    }
}