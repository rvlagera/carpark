package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.core.service.SystemParameterService
import dev.themobileapps.cp3.pos.config.AppProperties
import org.springframework.stereotype.Service

@Service
class FeatureService(
    private val properties: AppProperties,
    private val systemParameterService: SystemParameterService
)  {

    fun isFeatureEnabled(feature: String): Boolean {
        var result = false

        // facility name from system parameter
        val value = systemParameterService.getParameterValue("Facility Name")
        if (!value.isNullOrBlank()) {
            val featureCode = "${feature}_(${value.trim()})"
            // compute md5 hash
            val md5 = java.security.MessageDigest.getInstance("MD5")
            val hashBytes = md5.digest(featureCode.toByteArray())
            // get only 32 characters
            val hashString = hashBytes.joinToString("") { "%02x".format(it) }.take(32)
            // check properties enabled features
            if (properties.enabledFeatures.contains(hashString.lowercase())) {
                result = true
            }
        }

        return result
    }

}