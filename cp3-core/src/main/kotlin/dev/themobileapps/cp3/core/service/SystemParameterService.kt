package dev.themobileapps.cp3.core.service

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

    fun getParameterValue(key: String, applyTo: String?): String? {
        var result: String? = null

        if (applyTo != null) {
            var systemParameter = try {
                repository.findFirstByKeyAndAppliesTo(key, applyTo)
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