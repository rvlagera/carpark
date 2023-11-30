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

class PaymentView(view: TestPosView) {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var txtTimeOfEntry: JTextField
    lateinit var txtParkingDuration: JTextField
    lateinit var txtPlateNo: JTextField
    lateinit var txtParkerType: JTextField
    lateinit var txtLostTicket: JTextField
    lateinit var txtDiscountInfo: JTextField
    lateinit var txtCustomerInfo: JTextField
    lateinit var txtTotalAmount: JFormattedTextField
    lateinit var txtAmountTendered: JFormattedTextField
    lateinit var txtChangeDue: JFormattedTextField

    lateinit var btnSaveAndPrint: JButton
    lateinit var btnCancel: JButton
    var parentView: TestPosView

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
                    parentView.posInfo.transaction = null
                    view.frame.isEnabled = true
                    frame.dispose()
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

            val mniReserved = JMenuItem("<Reserved>")
            mniReserved.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0)
            mniReserved.addActionListener {
                controller.btnReservedAction(this@PaymentView, parentView)
            }

            val mniLostTicket = JMenuItem("Lost Ticket")
            mniLostTicket.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0)
            mniLostTicket.addActionListener {
                controller.btnLostTicketAction(this@PaymentView, parentView)
            }

            val mniDiscountInfo = JMenuItem("Discount Info")
            mniDiscountInfo.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F7, 0)
            mniDiscountInfo.addActionListener {
                controller.btnDiscountInfoAction(this@PaymentView, parentView)
            }

            val mniCustomerInfo = JMenuItem("Customer Info")
            mniCustomerInfo.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F8, 0)
            mniCustomerInfo.addActionListener {
                controller.btnCustomerInfoAction(this@PaymentView, parentView)
            }

            mnuAction.add(mniHelp)
            mnuAction.add(Separator())
            mnuAction.add(mniCar)
            mnuAction.add(mniMotorcycle)
            mnuAction.add(mniDelivery)
            mnuAction.add(mniReserved)
            mnuAction.add(Separator())
            mnuAction.add(mniLostTicket)
            mnuAction.add(mniDiscountInfo)
            mnuAction.add(mniCustomerInfo)

            menubar.add(mnuAction)

            panel = JPanel(MigLayout("wrap,fillx,insets 15 35 15 35", "fill,300:330"))
            panel.putClientProperty(
                FlatClientProperties.STYLE,
                "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            txtTimeOfEntry = JTextField()
            txtTimeOfEntry.isEnabled = false

            txtParkingDuration = JTextField()
            txtParkingDuration.isEnabled = false

            txtPlateNo = JTextField()
            txtPlateNo.addFocusListener(object : FocusAdapter() {
                override fun focusLost(e: FocusEvent?) {
                    CoroutineScope(Dispatchers.Swing).launch {
                        controller.updatePlateNo(this@PaymentView, parentView)
                    }
                }
            })

            txtParkerType = JTextField()
            txtParkerType.isEnabled = false

            txtLostTicket = JTextField()
            txtLostTicket.isEnabled = false

            txtDiscountInfo = JTextField()
            txtDiscountInfo.isEnabled = false

            txtCustomerInfo = JTextField()
            txtCustomerInfo.isEnabled = false

            txtTotalAmount = JFormattedTextField()
            txtTotalAmount.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("##,##0.00")))
            txtTotalAmount.horizontalAlignment = JTextField.RIGHT
            txtTotalAmount.isEnabled = false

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

            btnCancel = JButton("Cancel")
            btnCancel.putClientProperty(
                FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCancel.addActionListener {
                parentView.posInfo.transaction = null
                view.frame.isEnabled = true
                frame.dispose()
            }

//            val lblHeader = JLabel("Press F1 for Actions available")
//            lblHeader.horizontalAlignment
            panel.add(JLabel("Press F1 for Actions available", SwingConstants.CENTER), "span, align center")
            panel.add(JLabel("Time of Entry"), "gapy 3")
            panel.add(txtTimeOfEntry)
            panel.add(JLabel("Duration"), "gapy 3")
            panel.add(txtParkingDuration)
            panel.add(JLabel("Plate No."), "gapy 3")
            panel.add(txtPlateNo)
            panel.add(JLabel("Parker Type"), "gapy 3")
            panel.add(txtParkerType)
            panel.add(JLabel("Lost Ticket"), "gapy 3")
            panel.add(txtLostTicket)
            panel.add(JLabel("Discount Info"), "gapy 3")
            panel.add(txtDiscountInfo)
            panel.add(JLabel("Customer Info"), "gapy 3")
            panel.add(txtCustomerInfo)
            panel.add(JLabel("Total Amount"), "gapy 3")
            panel.add(txtTotalAmount)
            panel.add(JLabel("Tendered Amount"), "gapy 3")
            panel.add(txtAmountTendered)
            panel.add(JLabel("Change Due"), "gapy 3")
            panel.add(txtChangeDue)
            panel.add(btnSaveAndPrint, "gaptop 12, w 48%, split")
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