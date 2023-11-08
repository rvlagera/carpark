package dev.themobileapps.cp3.pos.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "pos")
class AppProperties {
    var processDelay: Int = 0
    lateinit var terminal: String
    lateinit var user: String

    override fun toString(): String {
        return "AppProperties(processDelay=$processDelay, terminal='$terminal', user='$user')"
    }

}