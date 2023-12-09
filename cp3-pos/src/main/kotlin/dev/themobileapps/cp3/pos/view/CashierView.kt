package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.CashierController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JPanel

class CashierView {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var btnIssueCard: JButton
    lateinit var btnEntryPos: JButton
    lateinit var btnExitPos: JButton
    lateinit var btnReprintOr: JButton
    lateinit var btnReprintVoid: JButton
    lateinit var btnTestPos: JButton
    lateinit var btnLogout: JButton

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("cashierController") as CashierController

    init {
        CoroutineScope(Dispatchers.Swing).launch {
            frame = JFrame()
            frame.title = "${properties.appTitle} (Cashier)"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    properties.user = ""
                    LoginView()
                    frame.dispose()
                }
            })

            panel = JPanel()
            panel.layout = MigLayout("wrap,fillx,insets 25 45 40 45",
                "fill,350:380")
            panel.putClientProperty(FlatClientProperties.STYLE,
                "arc:20;" +
                "[light]background:darken(@background,3%);" +
                "[dark]background:lighten(@background,3%);")

            btnIssueCard = JButton("Issue Card")
            btnIssueCard.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
            btnIssueCard.addActionListener {
            }

            btnEntryPos = JButton("Entry POS")
            btnEntryPos.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
            btnEntryPos.addActionListener {
            }

            btnExitPos = JButton("Exit POS")
            btnExitPos.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
            btnExitPos.addActionListener {
            }

            btnReprintOr = JButton("Reprint O.R.")
            btnReprintOr.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
            btnReprintOr.addActionListener {
                controller.reprintOr(this@CashierView)
            }

            btnReprintVoid = JButton("Reprint Void")
            btnReprintVoid.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnReprintVoid.addActionListener {
                controller.reprintVoid(this@CashierView)
            }

            btnTestPos = JButton("Offsite POS")
            btnTestPos.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnTestPos.addActionListener {
                OffsitePosView()
                frame.dispose()
            }

            btnLogout = JButton("Logout")
            btnLogout.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
            btnLogout.addActionListener {
                properties.user = ""
                LoginView()
                frame.dispose()
            }

            panel.add(btnIssueCard, "gapy 10")
            panel.add(btnEntryPos, "gapy 10")
            panel.add(btnExitPos, "gapy 10")
            panel.add(btnReprintOr, "gapy 10")
            panel.add(btnReprintVoid, "gapy 10")
            panel.add(btnTestPos, "gapy 10")
            panel.add(btnLogout, "gapy 10")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }

    }

}