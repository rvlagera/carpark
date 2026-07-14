package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.dto.OpenShiftDto
import net.miginfocom.swing.MigLayout
import java.math.BigDecimal
import java.text.DecimalFormat
import javax.swing.*
import javax.swing.text.DefaultFormatterFactory
import javax.swing.text.NumberFormatter

class OpenShiftView(frame: JFrame, title: String) : JDialog(frame, title) {

    var result = OpenShiftDto()

    init {
        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val txtCashier = JTextField()

        val txtCashFund = JFormattedTextField()
        txtCashFund.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("#,##0.00")))
        txtCashFund.horizontalAlignment = JTextField.RIGHT
        txtCashFund.value = 0.0

        val btnOk = JButton("Start Shift")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            result.cashier = txtCashier.text
            result.cashFund = BigDecimal((txtCashFund.value).toString())
            isVisible = false
            dispose()
        }
        btnOk.multiClickThreshhold = 1000

        val btnCancel = JButton("Cancel")
        btnCancel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnCancel.addActionListener {
            result.proceed = false
            isVisible = false
            dispose()
        }
        btnCancel.multiClickThreshhold = 1000

        txtCashier.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Cashier")
        txtCashFund.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Cash Fund")

        panel.add(JLabel("Cashier"), "gapy 8")
        panel.add(txtCashier)
        panel.add(JLabel("Cash Fund"), "gapy 8")
        panel.add(txtCashFund)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): OpenShiftDto {
        isVisible = true
        return result;
    }

}