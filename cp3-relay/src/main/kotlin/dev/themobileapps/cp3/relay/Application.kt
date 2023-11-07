package dev.themobileapps.cp3.relay

import dev.themobileapps.cp3.relay.service.AppService
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.stereotype.Component

@SpringBootApplication
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}

@Component
class CommandLine(val appService: AppService) : CommandLineRunner {

    override fun run(vararg args: String?) {
        appService.run()
    }

}