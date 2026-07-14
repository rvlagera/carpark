package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.ExitPosController
import dev.themobileapps.cp3.pos.controller.OffsitePosController
import dev.themobileapps.cp3.pos.dto.PosInfoDto
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.FocusAdapter
import java.awt.event.FocusEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.text.DecimalFormat
import javax.swing.*
import javax.swing.text.DefaultFormatterFactory
import javax.swing.text.NumberFormatter

class ExitPosView(
    override var frame: JFrame,
    override var panel: JPanel,
    override var posInfo: PosInfoDto,
    override var transaction: RetailTransaction?
) : ParentPosView() {

    lateinit var txtTimeOfEntry: JTextField
    lateinit var txtPlateNo: JTextField
    lateinit var txtTotalAmount: JFormattedTextField
    lateinit var txtAmountTendered: JFormattedTextField
    lateinit var txtChangeDue: JFormattedTextField
    lateinit var btnNewTrans: JButton
    lateinit var btnLostTicket: JButton
    lateinit var btnReprintOr: JButton
    lateinit var btnClose: JButton
    lateinit var btnIssueTicket: JButton

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("exitPosController") as ExitPosController

    init {
        CoroutineScope(Dispatchers.Swing).launch {
            posInfo = PosInfoDto()

            frame = JFrame("${properties.appTitle} - ${properties.terminal}")
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    controller.closeView(this@ExitPosView)
                }
            })

            panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,300:330"))
            panel.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            txtTimeOfEntry = JTextField()
            txtTimeOfEntry.horizontalAlignment = JTextField.RIGHT

            txtPlateNo = JTextField()
            txtPlateNo.horizontalAlignment = JTextField.RIGHT

            txtTotalAmount = JFormattedTextField()
            txtTotalAmount.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("#,##0.00")))
            txtTotalAmount.horizontalAlignment = JTextField.RIGHT
            txtTotalAmount.value = 0.0

            txtAmountTendered = JFormattedTextField()
            txtAmountTendered.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("#,##0.00")))
            txtAmountTendered.horizontalAlignment = JTextField.RIGHT
            txtAmountTendered.value = 0.0
            txtAmountTendered.addFocusListener(object : FocusAdapter() {
                override fun focusLost(e: FocusEvent?) {
                    CoroutineScope(Dispatchers.Swing).launch {
                        controller.recomputeChangeDue(this@ExitPosView)
                    }
                }
            })

            txtChangeDue = JFormattedTextField()
            txtChangeDue.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("#,##0.00")))
            txtChangeDue.horizontalAlignment = JTextField.RIGHT
            txtChangeDue.value = 0.0

            btnNewTrans = JButton("New Transaction")
            btnNewTrans.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnNewTrans.addActionListener {
                //btnNewTrans.isEnabled = false
                controller.newTransaction(this@ExitPosView)
            }
            btnNewTrans.multiClickThreshhold = 1000

            btnClose = JButton("Close")
            btnClose.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnClose.addActionListener {
                controller.closeView(this@ExitPosView)
            }
            btnClose.multiClickThreshhold = 1000

            btnLostTicket = JButton("Lost Ticket")
            btnLostTicket.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnLostTicket.addActionListener {
                controller.lostTicket(this@ExitPosView)
            }
            btnLostTicket.multiClickThreshhold = 1000

            btnReprintOr = JButton("Reprint O.R.")
            btnReprintOr.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnReprintOr.addActionListener {
                controller.reprintOr(this@ExitPosView)
            }
            btnReprintOr.multiClickThreshhold = 1000

            btnIssueTicket = JButton("Issue Ticket")
            btnIssueTicket.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnIssueTicket.addActionListener {
                controller.issueTicket(this@ExitPosView)
            }
            btnIssueTicket.multiClickThreshhold = 1000

            panel.add(JLabel("Time of Entry"), "gapy 8")
            panel.add(txtTimeOfEntry)
            panel.add(JLabel("Plate No."), "gapy 8")
            panel.add(txtPlateNo)
            panel.add(JLabel("Total Amount"), "gapy 8")
            panel.add(txtTotalAmount)
            panel.add(JLabel("Tendered Amount"), "gapy 8")
            panel.add(txtAmountTendered)
            panel.add(JLabel("Change Due"), "gapy 8")
            panel.add(txtChangeDue)

            panel.add(btnNewTrans, "gaptop 12, w 48%, split")
            panel.add(btnClose, "w 48%, wrap")
            panel.add(btnLostTicket, "w 48%, split")
            panel.add(btnReprintOr, "w 48%, wrap")
            panel.add(btnIssueTicket, "w 48%, wrap")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true

            // initial component status
            txtTimeOfEntry.isEnabled = false
            txtPlateNo.isEnabled = false
            txtTotalAmount.isEnabled = false
            txtAmountTendered.isEnabled = false
            txtChangeDue.isEnabled = false

            btnNewTrans.isEnabled = true
            btnLostTicket.isEnabled = true
            btnLostTicket.isEnabled = true
            btnReprintOr.isEnabled = true
            btnNewTrans.requestFocus()

            CoroutineScope(Dispatchers.Default).launch {
                controller.clearCustomerDisplay()
            }
        }

    }

    override fun updateDisplay() {
        controller.updateDisplay(this)
    }

}