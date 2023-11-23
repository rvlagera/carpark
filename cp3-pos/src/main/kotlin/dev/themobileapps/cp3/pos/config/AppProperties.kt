package dev.themobileapps.cp3.pos.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "pos")
class AppProperties {
    lateinit var appTitle: String
    var processDelay: Int = 0
    lateinit var terminal: String
    var user: String = ""
    lateinit var serialPort: SerialPort

    override fun toString(): String {
        return "AppProperties(appTitle='$appTitle', processDelay=$processDelay, terminal='$terminal', user='$user', serialPort=$serialPort)"
    }

}