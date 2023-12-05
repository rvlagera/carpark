package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.LostTicketController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*
import javax.swing.*
import javax.swing.text.DateFormatter
import javax.swing.text.DefaultFormatterFactory
import javax.swing.text.NumberFormatter

class LostTicketView(view: TestPosView) {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var lblHeader: JLabel
    lateinit var txtTimeOfEntry: JFormattedTextField
    lateinit var btnNext: JButton
    lateinit var btnCancel: JButton
    val parentView: TestPosView

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("lostTicketController") as LostTicketController

    init {
        parentView = view

        CoroutineScope(Dispatchers.Swing).launch {
            parentView.frame.isEnabled = false

            frame = JFrame()
            frame.title = "${properties.appTitle} - Lost Ticket"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    parentView.posInfo.transaction = null
                    view.frame.isEnabled = true
                    frame.dispose()
                }
            })

            panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,300:330"))
            panel.putClientProperty(
                FlatClientProperties.STYLE,
                "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            txtTimeOfEntry = JFormattedTextField()
            txtTimeOfEntry.formatterFactory = DefaultFormatterFactory(DateFormatter(SimpleDateFormat("MM/dd/yyyy hh:mm a")))
            txtTimeOfEntry.value = Date.from(
                LocalDateTime.now().minusHours(properties.lostTicketHours.toLong())
                    .atZone(ZoneId.systemDefault()).toInstant())

            btnNext = JButton("Next")
            btnNext.putClientProperty(
                FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
            btnNext.addActionListener {
                controller.nextStage(this@LostTicketView, parentView)
            }

            btnCancel = JButton("Cancel")
            btnCancel.putClientProperty(
                FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCancel.addActionListener {
                parentView.posInfo.transaction = null
                parentView.frame.isEnabled = true
                frame.dispose()
            }

            lblHeader = JLabel("Enter Date and Time of Entry", SwingConstants.CENTER)
            panel.add(lblHeader)
            panel.add(JLabel("Time of Entry"), "gapy 8")
            panel.add(txtTimeOfEntry)

            panel.add(btnNext, "gaptop 12, w 48%, split")
            panel.add(btnCancel, "w 48%, wrap")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }

    }
}