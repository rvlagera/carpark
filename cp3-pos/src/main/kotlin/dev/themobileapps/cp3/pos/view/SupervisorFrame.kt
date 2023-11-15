package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.core.service.SupervisorService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.configuration.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import javax.swing.*

@Controller
class SupervisorFrame(
    private val properties: AppProperties,
    private val supervisorService: SupervisorService
) {

    private val frame = JFrame("CarPark v3 - POS (Supervisor)")
    private val panel = JPanel()
    private val btnOpenDay = JButton("Open Transaction Day")
    private val btnOpenShift = JButton("Open Cashier Shift")
    private val btnCloseShift = JButton("Close Cashier Shift")
    private val btnCloseDay = JButton("Close Transaction Day")
    private val btnReports = JButton("Reports")
    private val btnReprintOr = JButton("Reprint O.R.")
    private val btnVoidOr = JButton("Void O.R.")
    private val btnReprintVoid = JButton("Reprint Void")
    private val btnBackupDatabase = JButton("Backup Database")
    private val btnLogout = JButton("Logout")

    init {
        frame.defaultCloseOperation = JFrame.DISPOSE_ON_CLOSE
        frame.isResizable = false

        panel.layout = MigLayout("wrap,fillx,insets 25 45 40 45",
            "fill,350:380")

        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        btnOpenDay.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOpenDay.addActionListener {
        }
        btnOpenShift.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOpenShift.addActionListener {
        }
        btnCloseShift.putClientProperty(
                FlatClientProperties.STYLE, "" +
        "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
        btnCloseShift.addActionListener {
        }
        btnCloseDay.putClientProperty(
                FlatClientProperties.STYLE, "" +
        "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
        btnCloseDay.addActionListener {
        }
        btnReports.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnReports.addActionListener {
        }
        btnReprintOr.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnReprintOr.addActionListener {
        }
        btnVoidOr.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnVoidOr.addActionListener {
        }
        btnReprintVoid.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnReprintVoid.addActionListener {
        }
        btnBackupDatabase.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnBackupDatabase.addActionListener {
        }
        btnLogout.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")


        btnLogout.addActionListener {
            val loginFrame = ApplicationContextProvider.getBean("loginFrame") as LoginFrame
            loginFrame.setVisible()
            frame.dispose()
        }

        btnOpenDay.addActionListener {
            supervisorService.openDay(properties.terminal, properties.user)
        }

        btnOpenShift.addActionListener {
            supervisorService.openShift(properties.terminal, properties.user, "errol", BigDecimal(100))
        }

        panel.add(btnOpenDay, "gapy 10")
        panel.add(btnOpenShift, "gapy 10")
        panel.add(btnCloseShift, "gapy 10")
        panel.add(btnCloseDay, "gapy 10")
        panel.add(btnReports, "gapy 10")
        panel.add(btnReprintOr, "gapy 10")
        panel.add(btnVoidOr, "gapy 10")
        panel.add(btnReprintVoid, "gapy 10")
        panel.add(btnBackupDatabase, "gapy 10")
        panel.add(btnLogout, "gapy 10")

        frame.add(panel)
        frame.pack()
        frame.setLocationRelativeTo(null)

    }

    fun setVisible() {
        frame.isVisible = true
    }

    fun dispose() {
        frame.dispose()
    }
}