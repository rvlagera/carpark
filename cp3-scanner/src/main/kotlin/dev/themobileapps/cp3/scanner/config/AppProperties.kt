package dev.themobileapps.cp3.scanner.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "scanner")
class AppProperties {
    var processDelay: Int = 0
    var serialPortDelay: Int = 0
    var processTimeout: Int = 0
    lateinit var terminal: String
    lateinit var printerPort: String
    lateinit var serialPort: SerialPort

    override fun toString(): String {
        return "AppProperties(processDelay=$processDelay, serialPortDelay=$serialPortDelay, " +
                "processTimeout=$processTimeout, terminal='$terminal', printerPort='$printerPort', " +
                "serialPort=$serialPort)"
    }

}

