package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import dev.themobileapps.cp3.pos.controller.SupervisorReportController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel

class SupervisorReportView {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var lblHeader: JLabel
    lateinit var btnShiftSummary: JButton
    lateinit var btnXReading: JButton
    lateinit var btnZReading: JButton
    lateinit var btnEJournal: JButton
    lateinit var btnBack: JButton

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("supervisorReportController") as SupervisorReportController

    init {
        CoroutineScope(Dispatchers.Swing).launch {
            frame = JFrame()
            frame.title = "${properties.appTitle} - Supervisor Reports"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    SupervisorView()
                    frame.dispose()
                }
            })

            panel = JPanel()
            panel.layout = MigLayout("wrap,fillx,insets 25 45 40 45",
                "fill,350:380")
            panel.putClientProperty(
                FlatClientProperties.STYLE,
                "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            btnShiftSummary = JButton("Shift Summary")
            btnShiftSummary.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnShiftSummary.addActionListener {
                controller.shiftSummary(this@SupervisorReportView)
            }

            btnXReading = JButton("X-Reading (Shift)")
            btnXReading.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnXReading.addActionListener {
                controller.xReading(this@SupervisorReportView)
            }

            btnZReading = JButton("Z-Reading (Day)")
            btnZReading.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnZReading.addActionListener {
                controller.zReading(this@SupervisorReportView)
            }

            btnEJournal = JButton("E-Journal")
            btnEJournal.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnEJournal.addActionListener {
                controller.eJournal(this@SupervisorReportView)
            }

            btnBack = JButton("Back to Supervisor")
            btnBack.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnBack.addActionListener {
                SupervisorView()
                frame.dispose()
            }

            panel.add(btnShiftSummary, "gapy 10")
            panel.add(btnXReading, "gapy 10")
            panel.add(btnZReading, "gapy 10")
            panel.add(btnEJournal, "gapy 10")
            panel.add(btnBack, "gapy 10")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }
    }
}