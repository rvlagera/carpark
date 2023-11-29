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
import java.awt.event.KeyEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.*

class PaymentView(view: TestPosView) {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var txtTimeOfEntry: JTextField
    lateinit var txtDuration: JTextField
    lateinit var txtPlateNo: JTextField
    lateinit var txtParkerType: JTextField
    lateinit var txtLostCard: JTextField
    lateinit var txtDiscountInfo: JTextField
    lateinit var txtCustomerInfo: JTextField
    lateinit var txtTotalAmount: JTextField
    lateinit var txtAmountTendered: JTextField
    lateinit var txtChangeDue: JTextField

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
            val mniCar = JMenuItem("Car")
            mniCar.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0)
            val mniMotorcycle = JMenuItem("Motorcycle")
            mniMotorcycle.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0)
            val mniDelivery = JMenuItem("Delivery")
            mniDelivery.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0)
            val mniReserved = JMenuItem("<Reserved>")
            mniDelivery.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0)
            val mniLostCard = JMenuItem("Lost Card")
            mniLostCard.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0)
            val mniDiscountInfo = JMenuItem("Discount Info")
            mniDiscountInfo.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F7, 0)
            val mniCustomerInfo = JMenuItem("Discount Info")
            mniCustomerInfo.accelerator = KeyStroke.getKeyStroke(KeyEvent.VK_F8, 0)

            mnuAction.add(mniHelp)
            mnuAction.add(mniCar)
            mnuAction.add(mniMotorcycle)
            mnuAction.add(mniDelivery)
            menubar.add(mnuAction)
            mnuAction.add(mniLostCard)

            panel = JPanel(MigLayout("wrap,fillx,insets 15 35 15 35", "fill,300:330"))
            panel.putClientProperty(
                FlatClientProperties.STYLE,
                "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            txtTimeOfEntry = JTextField()
            txtDuration = JTextField()
            txtPlateNo = JTextField()
            txtParkerType = JTextField()
            txtLostCard = JTextField()
            txtDiscountInfo = JTextField()
            txtCustomerInfo = JTextField()
            txtTotalAmount = JTextField()
            txtAmountTendered= JTextField()
            txtChangeDue = JTextField()

            btnSaveAndPrint = JButton("Save and Print")
            btnSaveAndPrint.putClientProperty(
                FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
            btnSaveAndPrint.addActionListener {
                controller.saveAndPrint(this@PaymentView)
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
            panel.add(txtDuration)
            panel.add(JLabel("Plate No."), "gapy 3")
            panel.add(txtPlateNo)
            panel.add(JLabel("Parker Type"), "gapy 3")
            panel.add(txtParkerType)
            panel.add(JLabel("Lost Card"), "gapy 3")
            panel.add(txtLostCard)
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
        }

    }
}