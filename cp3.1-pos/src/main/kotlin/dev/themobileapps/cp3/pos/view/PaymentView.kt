package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.PaymentController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.event.*
import java.text.DecimalFormat
import javax.swing.*
import javax.swing.JToolBar.Separator
import javax.swing.text.DefaultFormatterFactory
import javax.swing.text.NumberFormatter

class PaymentView(view: ParentPosView) {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var txtTimeOfEntry: JTextField
    lateinit var txtParkingDuration: JTextField
    lateinit var txtPlateNo: JTextField
    lateinit var txtParkerType: JTextField
    lateinit var txtLostTicket: JTextField
    lateinit var txtComplimentary: JTextField
    lateinit var txtDiscountInfo: JTextField
    lateinit var txtCustomerInfo: JTextField
    lateinit var txtPaymentTypeInfo: JTextField
    lateinit var txtTotalAmount: JFormattedTextField
    lateinit var txtAmountTendered: JFormattedTextField
    lateinit var txtChangeDue: JFormattedTextField

    lateinit var btnSaveAndPrint: JButton
    lateinit var btnCancel: JButton
    var parentView: ParentPosView

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("paymentController") as PaymentController

    init {
        parentView = view

        CoroutineScope(Dispatchers.Swing).launch {
            parentView.frame.isEnabled = false

            frame = JFrame()
            frame.title = "${properties.appTitle} - Payment"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    controller.cancelTransaction(this@PaymentView, parentView)
                }
            })

            val menubar = JMenuBar()
            val mnuAction = JMenu("Action")

            val mniHelp = JMenuItem("Help")
            mniHelp.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0)
            mniHelp.addActionListener {
                controller.btnHelpAction(this@PaymentView)
            }

            val mniCar = JMenuItem("Car")
            mniCar.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0)
            mniCar.addActionListener {
                controller.btnCarAction(this@PaymentView, parentView)
            }
            mniCar.multiClickThreshhold = 1000

            val mniMotorcycle = JMenuItem("Motorcycle")
            mniMotorcycle.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0)
            mniMotorcycle.addActionListener {
                controller.btnMotorcycleAction(this@PaymentView, parentView)
            }

            val mniDelivery = JMenuItem("Delivery")
            mniDelivery.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0)
            mniDelivery.addActionListener {
                controller.btnDeliveryAction(this@PaymentView, parentView)
            }
            mniDelivery.multiClickThreshhold = 1000

            val mniParkerType = JMenuItem("Parker Type")
            mniParkerType.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0)
            mniParkerType.addActionListener {
                controller.btnParkerTypeAction(this@PaymentView, parentView)
            }
            mniParkerType.multiClickThreshhold = 1000

            val mniComplimentary = JMenuItem("Complimentary")
            mniComplimentary.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0)
            mniComplimentary.addActionListener {
                controller.btnComplimentaryAction(this@PaymentView, parentView)
            }
            mniComplimentary.multiClickThreshhold = 1000

            val mniLostTicket = JMenuItem("Lost Ticket")
            mniLostTicket.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F7, 0)
            mniLostTicket.addActionListener {
                controller.btnLostTicketAction(this@PaymentView, parentView)
            }
            mniLostTicket.multiClickThreshhold = 1000

            val mniDiscountInfo = JMenuItem("Discount Info")
            mniDiscountInfo.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F8, 0)
            mniDiscountInfo.addActionListener {
                controller.btnDiscountInfoAction(this@PaymentView, parentView)
            }
            mniDiscountInfo.multiClickThreshhold = 1000

            val mniCustomerInfo = JMenuItem("Customer Info")
            mniCustomerInfo.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0)
            mniCustomerInfo.addActionListener {
                controller.btnCustomerInfoAction(this@PaymentView, parentView)
            }
            mniCustomerInfo.multiClickThreshhold = 1000

            val mniUpdateNotes = JMenuItem("Update Notes")
            mniUpdateNotes.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F10, 0)
            mniUpdateNotes.addActionListener {
                controller.btnUpdateNotesAction(this@PaymentView, parentView)
            }
            mniUpdateNotes.multiClickThreshhold = 1000

            val mniPaymentType = JMenuItem("Payment Type")
            mniPaymentType.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0)
            mniPaymentType.addActionListener {
                controller.btnPaymentTypeAction(this@PaymentView, parentView)
            }
            mniPaymentType.multiClickThreshhold = 1000

            mnuAction.add(mniHelp)
            mnuAction.add(Separator())
            mnuAction.add(mniCar)
            mnuAction.add(mniMotorcycle)
            mnuAction.add(mniDelivery)
            mnuAction.add(mniParkerType)
            mnuAction.add(Separator())
            mnuAction.add(mniComplimentary)
            mnuAction.add(mniLostTicket)
            mnuAction.add(mniDiscountInfo)
            mnuAction.add(mniCustomerInfo)
            mnuAction.add(Separator())
            mnuAction.add(mniUpdateNotes)
            mnuAction.add(mniPaymentType)

            menubar.add(mnuAction)

            panel = JPanel(MigLayout("wrap,fillx,insets 15 35 15 35",
                "fill,300:330",
                "[][]2[][]2[][]2[][]2[][]2[][]2[][]2[][]2[][]2[][]2[][]2[][]2[]20[]5"))
            panel.putClientProperty(FlatClientProperties.STYLE,
                "arc:20;" +
                "[light]background:darken(@background,3%);" +
                "[dark]background:lighten(@background,3%);")

            val lblTimeOfEntry = JLabel("Time of Entry")
            lblTimeOfEntry.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtTimeOfEntry = JTextField()
            txtTimeOfEntry.isEnabled = false

            val lblDuration = JLabel("Duration")
            lblDuration.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtParkingDuration = JTextField()
            txtParkingDuration.isEnabled = false

            val lblPlateNo = JLabel("Plate No.")
            lblPlateNo.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtPlateNo = JTextField()
            txtPlateNo.addFocusListener(object : FocusAdapter() {
                override fun focusLost(e: FocusEvent?) {
                    CoroutineScope(Dispatchers.Swing).launch {
                        controller.updatePlateNo(this@PaymentView, parentView)
                    }
                }
            })

            val lblParkerType = JLabel("Parker Type")
            lblParkerType.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtParkerType = JTextField()
            txtParkerType.isEnabled = false

            val lblComplimentary = JLabel("Complimentary")
            lblComplimentary.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtComplimentary = JTextField()
            txtComplimentary.isEnabled = false

            val lblLostTicket = JLabel("Lost Ticket / Notes")
            lblLostTicket.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtLostTicket = JTextField()
            txtLostTicket.isEnabled = false

            val lblDiscountInfo = JLabel("Discount Info")
            lblDiscountInfo.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtDiscountInfo = JTextField()
            txtDiscountInfo.isEnabled = false

            val lblCustomerInfo = JLabel("Customer Info")
            lblCustomerInfo.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtCustomerInfo = JTextField()
            txtCustomerInfo.isEnabled = false

            val lblPaymentTypeInfo = JLabel("PaymentType Info")
            lblPaymentTypeInfo.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtPaymentTypeInfo = JTextField()
            txtPaymentTypeInfo.isEnabled = false

            val lblTotalAmount = JLabel("Total Amount")
            lblTotalAmount.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtTotalAmount = JFormattedTextField()
            txtTotalAmount.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("##,##0.00")))
            txtTotalAmount.horizontalAlignment = JTextField.RIGHT
            txtTotalAmount.isEnabled = false

            val lblAmountTendered = JLabel("Amount Tendered")
            lblAmountTendered.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtAmountTendered = JFormattedTextField()
            txtAmountTendered.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("##,##0.00")))
            txtAmountTendered.horizontalAlignment = JTextField.RIGHT
            txtAmountTendered.addFocusListener(object : FocusAdapter() {
                override fun focusLost(e: FocusEvent?) {
                    CoroutineScope(Dispatchers.Swing).launch {
                        controller.recomputeChangeDue(this@PaymentView, parentView)
                    }
                }
            })

            val lblChangeDue = JLabel("Change Due")
            lblChangeDue.putClientProperty(FlatClientProperties.STYLE, "font:plain -2")
            txtChangeDue = JFormattedTextField()
            txtChangeDue.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("##,##0.00")))
            txtChangeDue.horizontalAlignment = JTextField.RIGHT
            txtChangeDue.isEnabled = false

            btnSaveAndPrint = JButton("Save and Print")
            btnSaveAndPrint.putClientProperty(
                FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
            btnSaveAndPrint.addActionListener {
                controller.saveAndPrint(this@PaymentView, parentView)
            }
            btnSaveAndPrint.multiClickThreshhold = 1000

            btnCancel = JButton("Cancel")
            btnCancel.putClientProperty(
                FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCancel.addActionListener {
                controller.cancelTransaction(this@PaymentView, parentView)
            }
            btnCancel.multiClickThreshhold = 1000

            panel.add(JLabel("Press F1 for Actions available", SwingConstants.CENTER), "span, align center")
            panel.add(lblTimeOfEntry)
            panel.add(txtTimeOfEntry)
            panel.add(lblDuration)
            panel.add(txtParkingDuration)
            panel.add(lblPlateNo)
            panel.add(txtPlateNo)
            panel.add(lblParkerType)
            panel.add(txtParkerType)
            panel.add(lblComplimentary)
            panel.add(txtComplimentary)
            panel.add(lblLostTicket)
            panel.add(txtLostTicket)
            panel.add(lblDiscountInfo)
            panel.add(txtDiscountInfo)
            panel.add(lblCustomerInfo)
            panel.add(txtCustomerInfo)
            panel.add(lblPaymentTypeInfo)
            panel.add(txtPaymentTypeInfo)
            panel.add(lblTotalAmount)
            panel.add(txtTotalAmount)
            panel.add(lblAmountTendered)
            panel.add(txtAmountTendered)
            panel.add(lblChangeDue)
            panel.add(txtChangeDue)
            panel.add(btnSaveAndPrint, "w 48%, split")
            panel.add(btnCancel, "w 48%, wrap")

            frame.jMenuBar = menubar
            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true

            CoroutineScope(Dispatchers.Default).launch {
                controller.clearDisplay(this@PaymentView)
                controller.computeParkingFee(this@PaymentView, parentView)
                controller.updateDisplay(this@PaymentView, parentView)
            }
        }

    }
}