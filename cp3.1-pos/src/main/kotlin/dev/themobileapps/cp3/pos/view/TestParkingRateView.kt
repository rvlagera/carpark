package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.controller.TestParkingRateController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.util.Date
import javax.swing.JButton
import javax.swing.JComboBox
import javax.swing.JDialog
import javax.swing.JFormattedTextField
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.JTextField
import javax.swing.text.DateFormatter
import javax.swing.text.DefaultFormatterFactory
import javax.swing.text.NumberFormatter

class TestParkingRateView(frame: JFrame, title: String) : JDialog(frame, title) {

    lateinit var txtTimeOfEntry: JFormattedTextField
    lateinit var txtTimeOfExit: JFormattedTextField
    lateinit var cbParkerType: JComboBox<String>
    lateinit var txtParkingRate: JFormattedTextField
    lateinit var txtRateCodes: JTextArea
    lateinit var btnCompute: JButton

    private val controller = ApplicationContextProvider.getBean("testParkingRateController") as TestParkingRateController

    init {
        defaultCloseOperation = DISPOSE_ON_CLOSE
        isResizable = false

        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,300:330"))
        panel.putClientProperty(
            FlatClientProperties.STYLE,
            "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);"
        )

        val now = Date.from(controller.getNow().atZone(ZoneId.systemDefault()).toInstant())

        txtTimeOfEntry = createDateTimeField(now)
        txtTimeOfExit = createDateTimeField(now)

        val parkerTypes = controller.getParkerTypeCodes()
        cbParkerType = JComboBox(parkerTypes)
        val defaultParkerTypeIndex = parkerTypes.indexOf(controller.getDefaultParkerType())
        if (defaultParkerTypeIndex >= 0) {
            cbParkerType.selectedIndex = defaultParkerTypeIndex
        }

        txtParkingRate = JFormattedTextField()
        txtParkingRate.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("##,##0.00")))
        txtParkingRate.horizontalAlignment = JTextField.RIGHT
        txtParkingRate.value = 0.0
        txtParkingRate.isEnabled = false

        txtRateCodes = JTextArea(3, 0)
        txtRateCodes.lineWrap = true
        txtRateCodes.wrapStyleWord = true
        txtRateCodes.isEditable = false

        btnCompute = JButton("Compute")
        btnCompute.putClientProperty(
            FlatClientProperties.STYLE,
            "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);"
        )
        btnCompute.addActionListener {
            controller.compute(this@TestParkingRateView)
        }
        btnCompute.multiClickThreshhold = 1000

        panel.add(JLabel("Entry Date/Time"), "gapy 8")
        panel.add(txtTimeOfEntry)
        panel.add(JLabel("Exit Date/Time"), "gapy 8")
        panel.add(txtTimeOfExit)
        panel.add(JLabel("Parker Type"), "gapy 8")
        panel.add(cbParkerType)
        panel.add(JLabel("Parking Rate"), "gapy 8")
        panel.add(txtParkingRate)
        panel.add(JLabel("Rate Codes"), "gapy 8")
        panel.add(JScrollPane(txtRateCodes))
        panel.add(btnCompute, "gaptop 12")

        add(panel)
        pack()
        setLocationRelativeTo(frame)
    }

    private fun createDateTimeField(value: Date): JFormattedTextField {
        val dateFormat = SimpleDateFormat("MM/dd/yyyy hh:mm a").apply {
            isLenient = false
        }
        return JFormattedTextField().apply {
            formatterFactory = DefaultFormatterFactory(DateFormatter(dateFormat))
            this.value = value
        }
    }

    fun showDialog() {
        isVisible = true
    }
}
