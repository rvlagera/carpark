package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.ScanTicketController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.*

class ScanTicketView(view: TestPosView) {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var lblHeader: JLabel
    lateinit var txtCardUid: JTextField
    lateinit var btnNext: JButton
    lateinit var btnCancel: JButton
    val parentView: TestPosView

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("scanTicketController") as ScanTicketController

    init {
        parentView = view

        CoroutineScope(Dispatchers.Swing).launch {
            parentView.frame.isEnabled = false

            frame = JFrame()
            frame.title = "${properties.appTitle} - Scan Ticket"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    controller.closeSerialPort()
                    parentView.posInfo.transaction = null
                    view.frame.isEnabled = true
                    frame.dispose()
                }
            })

            panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,300:330"))
            panel.putClientProperty(FlatClientProperties.STYLE,
                "arc:20;" +
                "[light]background:darken(@background,3%);" +
                "[dark]background:lighten(@background,3%);")

            txtCardUid = JTextField()

            btnNext = JButton("Next")
            btnNext.putClientProperty(FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
            btnNext.addActionListener {
                controller.nextStage(this@ScanTicketView, parentView)
            }

            btnCancel = JButton("Cancel")
            btnCancel.putClientProperty(FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCancel.addActionListener {
                controller.closeSerialPort()
                parentView.posInfo.transaction = null
                parentView.frame.isEnabled = true
                frame.dispose()
            }

            lblHeader = JLabel("Scan ticket or entry Card UID", SwingConstants.CENTER)
            panel.add(lblHeader)
            panel.add(JLabel("Card UID or Plate No."), "gapy 8")
            panel.add(txtCardUid)

            panel.add(btnNext, "gaptop 12, w 48%, split")
            panel.add(btnCancel, "w 48%, wrap")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }

        CoroutineScope(Dispatchers.Default).launch {
            controller.waitForScan(this@ScanTicketView, parentView)
        }
    }
}