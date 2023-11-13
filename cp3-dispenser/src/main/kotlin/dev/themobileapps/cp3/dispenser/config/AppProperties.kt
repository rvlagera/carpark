package dev.themobileapps.cp3.dispenser.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "dispenser-qr")
class AppProperties {
    var processDelay: Int = 0
    var serialPortDelay: Int = 0
    var processTimeout: Int = 0
    lateinit var pushedTimeRange: String
    lateinit var terminal: String
    lateinit var printerPort: String
    lateinit var mainVideo: String
    lateinit var voicePrompt1: String
    lateinit var serialPort: SerialPort

    override fun toString(): String {
        return "AppProperties(processDelay=$processDelay, serialPortDelay=$serialPortDelay, " +
                "processTimeout=$processTimeout, pushedTimeRange='$pushedTimeRange', terminal='$terminal', " +
                "printerPort='$printerPort', mainVideo='$mainVideo', voicePrompt1='$voicePrompt1', " +
                "serialPort=$serialPort)"
    }

}

