package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.IssueTicketController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.util.*
import javax.swing.*
import javax.swing.text.DateFormatter
import javax.swing.text.DefaultFormatterFactory

class IssueTicketView(view: ParentPosView) {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var lblHeader: JLabel
    lateinit var txtPlateNo: JTextField
    lateinit var cbParkerType: JComboBox<String>
    lateinit var btnSave: JButton
    lateinit var btnCancel: JButton
    lateinit var parkerTypes: Array<String>
    val parentView: ParentPosView

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("issueTicketController") as IssueTicketController

    init {
        parentView = view

        CoroutineScope(Dispatchers.Swing).launch {
            parentView.frame.isEnabled = false

            frame = JFrame()
            frame.title = "${properties.appTitle} - Issue Ticket"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    controller.cancelTransaction(this@IssueTicketView, parentView)
                }
            })

            panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,300:330"))
            panel.putClientProperty(
                FlatClientProperties.STYLE,
                "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            txtPlateNo = JFormattedTextField()

            parkerTypes = controller.getParkerTypeCodes()

            cbParkerType = JComboBox(parkerTypes)
            cbParkerType.selectedIndex = parkerTypes.indexOf(controller.getDefaultParkerType())

            btnSave = JButton("Save")
            btnSave.putClientProperty(
                FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
            btnSave.addActionListener {
                controller.saveTransaction(this@IssueTicketView, parentView)
            }
            btnSave.multiClickThreshhold = 1000

            btnCancel = JButton("Cancel")
            btnCancel.putClientProperty(
                FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCancel.addActionListener {
                controller.cancelTransaction(this@IssueTicketView, parentView)
            }
            btnCancel.multiClickThreshhold = 1000

            lblHeader = JLabel("Enter Plate No.", SwingConstants.CENTER)
            panel.add(lblHeader)
            panel.add(JLabel("Plate No."), "gapy 8")
            panel.add(txtPlateNo)
            panel.add(JLabel("Parker Type"), "gapy 8")
            panel.add(cbParkerType)

            panel.add(btnSave, "gaptop 12, w 48%, split")
            panel.add(btnCancel, "w 48%, wrap")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }

    }
}