package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.configuration.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import org.springframework.stereotype.Controller
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JPanel

@Controller
class CashierFrame {

    private val frame = JFrame("CarPark v3 - POS (Cashier)")
    private val panel = JPanel()
    private val btnIssueCard = JButton("Issue CArd")
    private val btnEntryPos = JButton("Entry POS")
    private val btnExitPos = JButton("Exit POS")
    private val btnReprintOr = JButton("Reprint O.R.")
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

        btnIssueCard.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnIssueCard.addActionListener {
        }
        btnEntryPos.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnEntryPos.addActionListener {
        }
        btnExitPos.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnExitPos.addActionListener {
        }
        btnReprintOr.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnReprintOr.addActionListener {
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

        panel.add(btnIssueCard, "gapy 10")
        panel.add(btnEntryPos, "gapy 10")
        panel.add(btnExitPos, "gapy 10")
        panel.add(btnReprintOr, "gapy 10")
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