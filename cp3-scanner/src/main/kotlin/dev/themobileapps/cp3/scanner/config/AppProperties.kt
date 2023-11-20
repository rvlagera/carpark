package dev.themobileapps.cp3.scanner.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "scanner")
class AppProperties {
    lateinit var appTitle: String
    var processDelay: Int = 0
    var serialPortDelay: Int = 0
    var processTimeout: Int = 0
    lateinit var terminal: String
    lateinit var mainVideo: String
    lateinit var voicePrompt1: String
    lateinit var serialPort: SerialPort

    override fun toString(): String {
        return "AppProperties(appTitle='$appTitle', processDelay=$processDelay, serialPortDelay=$serialPortDelay, processTimeout=$processTimeout, terminal='$terminal', serialPort=$serialPort)"
    }


}

