package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.SupervisorController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import javax.swing.*


class SupervisorView() {

    val frame = JFrame("CarPark v3 - POS (Supervisor)")
    val panel = JPanel()
    val btnOpenDay = JButton("Open Transaction Day")
    val btnOpenShift = JButton("Open Cashier Shift")
    val btnCloseShift = JButton("Close Cashier Shift")
    val btnCloseDay = JButton("Close Transaction Day")
    val btnReports = JButton("Reports")
    val btnReprintOr = JButton("Reprint O.R.")
    val btnVoidOr = JButton("Void O.R.")
    val btnReprintVoid = JButton("Reprint Void")
    val btnBackupDatabase = JButton("Backup Database")
    val btnLogout = JButton("Logout")

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("supervisorController") as SupervisorController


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
            LoginView()
            frame.dispose()
        }

        btnOpenDay.addActionListener {
            controller.openDay(this@SupervisorView)
        }

        btnOpenShift.addActionListener {
            controller.openShift(this@SupervisorView)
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
        frame.isVisible = true

    }

    fun setVisible() {
        frame.isVisible = true
    }

    fun dispose() {
        frame.dispose()
    }
}