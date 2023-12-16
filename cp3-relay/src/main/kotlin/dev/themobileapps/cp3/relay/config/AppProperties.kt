package dev.themobileapps.cp3.relay.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "relay")
class AppProperties {
    var processDelay: Int = 0
    lateinit var relayRequestFolder: String
    lateinit var relayPort: SerialPortDto


}