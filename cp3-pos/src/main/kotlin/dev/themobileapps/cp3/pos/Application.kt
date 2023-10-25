package dev.themobileapps.cp3.pos

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont
import com.formdev.flatlaf.themes.FlatMacDarkLaf
import dev.themobileapps.cp3.pos.view.LoginFrame
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import java.awt.EventQueue
import java.awt.Font
import javax.swing.UIManager

@SpringBootApplication()
@ComponentScan(basePackages = arrayOf("dev.themobileapps.cp3"))
@EnableJpaRepositories("dev.themobileapps.cp3.core.repository")
@EntityScan("dev.themobileapps.cp3.core.model")
class Application

fun main(args: Array<String>) {
    FlatRobotoFont.install()
    UIManager.put("defaultFont", Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13))
    FlatMacDarkLaf.setup()

    val context = runApplication<Application>(*args)
    val loginFrame = context.getBean("loginFrame") as LoginFrame
    EventQueue.invokeLater {
        loginFrame.setVisible()
    }
}
