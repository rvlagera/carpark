package dev.themobileapps.cp3.relay.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "relay")
class AppProperties {
    var displayDelay: Int = 0
    lateinit var requestFolder: String
    lateinit var serialPort: SerialPort

    override fun toString(): String {
        return "AppProperties(displayDelay=$displayDelay, requestFolder='$requestFolder', serialPort=$serialPort)"
    }

}