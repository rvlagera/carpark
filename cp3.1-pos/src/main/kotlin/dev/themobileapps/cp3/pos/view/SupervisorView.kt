package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.SupervisorController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.*

class SupervisorView() {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var lblHeader: JLabel
    lateinit var btnOpenDay: JButton
    lateinit var btnOpenShift: JButton
    lateinit var btnCloseShift: JButton
    lateinit var btnCloseDay: JButton
    lateinit var btnReopen: JButton
    lateinit var btnReports: JButton
    lateinit var btnReprintOr: JButton
    lateinit var btnVoidOr: JButton
    lateinit var btnReprintVoid: JButton
    lateinit var btnBackupDatabase: JButton
    lateinit var btnTestParkingRate: JButton
    lateinit var btnVerifyParkingRate: JButton
    lateinit var btnLogout: JButton

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("supervisorController") as SupervisorController

    init {
        CoroutineScope(Dispatchers.Swing).launch {
            frame = JFrame()
            frame.title = "${properties.appTitle} - Supervisor"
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

            lblHeader = JLabel("", SwingConstants.CENTER)

            btnOpenDay = JButton("Open Transaction Day")
            btnOpenDay.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnOpenDay.addActionListener {
                controller.openDay(this@SupervisorView)
            }
            btnOpenDay.multiClickThreshhold = 1000

            btnOpenShift = JButton("Open Cashier Shift")
            btnOpenShift.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnOpenShift.addActionListener {
                controller.openShift(this@SupervisorView)
            }
            btnOpenShift.multiClickThreshhold = 1000

            btnCloseShift = JButton("Close Cashier Shift")
            btnCloseShift.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCloseShift.addActionListener {
                controller.closeShift(this@SupervisorView)
            }
            btnCloseShift.multiClickThreshhold = 1000

            btnCloseDay = JButton("Close Transaction Day")
            btnCloseDay.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCloseDay.addActionListener {
                controller.closeDay(this@SupervisorView)
            }
            btnCloseDay.multiClickThreshhold = 1000

            btnReopen = JButton("Reopen Transaction Day")
            btnReopen.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnReopen.addActionListener {
                controller.reopenDay(this@SupervisorView)
            }
            btnReopen.multiClickThreshhold = 1000

            btnReports = JButton("Reports")
            btnReports.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnReports.addActionListener {
                controller.reports(this@SupervisorView)
            }
            btnReports.multiClickThreshhold = 1000

            btnReprintOr = JButton("Reprint O.R.")
            btnReprintOr.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnReprintOr.addActionListener {
                controller.reprintOr(this@SupervisorView)
            }
            btnReprintOr.multiClickThreshhold = 1000

            btnVoidOr = JButton("Void O.R.")
            btnVoidOr.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnVoidOr.addActionListener {
                controller.voidOr(this@SupervisorView)
            }
            btnVoidOr.multiClickThreshhold = 1000

            btnReprintVoid = JButton("Reprint Void")
            btnReprintVoid.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnReprintVoid.addActionListener {
                controller.reprintVoid(this@SupervisorView)
            }
            btnReprintVoid.multiClickThreshhold = 1000

            btnBackupDatabase = JButton("Backup Database")
            btnBackupDatabase.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnBackupDatabase.addActionListener {
                controller.backupDatabase(this@SupervisorView)
            }
            btnBackupDatabase.multiClickThreshhold = 1000

            btnTestParkingRate = JButton("Test Parking Rate")
            btnTestParkingRate.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnTestParkingRate.addActionListener {
                controller.testParkingRate(this@SupervisorView)
            }
            btnTestParkingRate.multiClickThreshhold = 1000

            btnVerifyParkingRate = JButton("Verify Parking Rate")
            btnVerifyParkingRate.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnVerifyParkingRate.addActionListener {
                controller.verifyParkingRate(this@SupervisorView)
            }
            btnVerifyParkingRate.multiClickThreshhold = 1000

            btnLogout = JButton("Logout")
            btnLogout.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnLogout.addActionListener {
                properties.user = ""
                LoginView()
                frame.dispose()
            }
            btnLogout.multiClickThreshhold = 1000

            panel.add(lblHeader, "")
            panel.add(btnOpenDay, "gapy 10")
            panel.add(btnOpenShift, "gapy 10")
            panel.add(btnCloseShift, "gapy 10")
            panel.add(btnCloseDay, "gapy 10")
            panel.add(btnReopen, "gapy 10")
            panel.add(btnReports, "gapy 10")
            panel.add(btnReprintOr, "gapy 10")
            panel.add(btnVoidOr, "gapy 10")
            panel.add(btnReprintVoid, "gapy 10")
            panel.add(btnBackupDatabase, "gapy 10")
            panel.add(btnTestParkingRate, "gapy 10")
            panel.add(btnVerifyParkingRate, "gapy 10")
            panel.add(btnLogout, "gapy 10")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }

        controller.setHeaderDisplayAndButtonStatus(this@SupervisorView)

    }

}
