package dev.themobileapps.cp3.dispenser

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont
import com.formdev.flatlaf.themes.FlatMacDarkLaf
import dev.themobileapps.cp3.dispenser.service.AppService
import dev.themobileapps.cp3.dispenser.view.MainFrame
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.stereotype.Component
import java.awt.Font
import javax.swing.SwingUtilities
import javax.swing.UIManager

@SpringBootApplication
class Application

fun main(args: Array<String>) {
    FlatRobotoFont.install()
    UIManager.put("defaultFont", Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13))
    FlatMacDarkLaf.setup()

    runApplication<Application>(*args)

    SwingUtilities.invokeLater {
        MainFrame()
    }
}

@Component
class CommandLine(val appService: AppService) : CommandLineRunner {

    override fun run(vararg args: String?) {
        appService.run()
    }

}