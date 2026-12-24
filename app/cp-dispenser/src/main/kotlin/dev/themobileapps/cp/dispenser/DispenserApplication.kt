package dev.themobileapps.cp.dispenser

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont
import com.formdev.flatlaf.themes.FlatMacDarkLaf
import dev.themobileapps.cp.dispenser.service.AppService
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.stereotype.Component
import java.awt.Font
import javax.swing.UIManager

@SpringBootApplication
@ComponentScan(basePackages = ["dev.themobileapps.cp.dispenser", "dev.themobileapps.cp.core"])
@EnableJpaRepositories("dev.themobileapps.cp.core.repository")
@EntityScan("dev.themobileapps.cp.core.model")
class DispenserApplication

fun main(args: Array<String>) {
    FlatRobotoFont.install()
    UIManager.put("defaultFont", Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14))
    FlatMacDarkLaf.setup()

    runApplication<DispenserApplication>(*args)
}

@Component
class CommandLine(val appService: AppService) : CommandLineRunner {

    override fun run(vararg args: String?) {
        appService.run()
    }

}