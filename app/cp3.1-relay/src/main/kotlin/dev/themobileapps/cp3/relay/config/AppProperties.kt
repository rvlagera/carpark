package dev.themobileapps.cp3.relay.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "relay")
class AppProperties {
    var processDelay: Int = 0
    lateinit var relayRequestFolder: String
    var retryActivation: Boolean = false
    var delayBeforeRetry: Int = 0
    var retryActiveDuration: Int = 0
    lateinit var relayPort: SerialPortDto

    override fun toString(): String {
        return "AppProperties(processDelay=$processDelay, relayRequestFolder='$relayRequestFolder', retryActivation=$retryActivation, delayBeforeRetry=$delayBeforeRetry, retryActiveDuration=$retryActiveDuration, relayPort=$relayPort)"
    }

}