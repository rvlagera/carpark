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

    var result = OpenShiftDto(openShift = false)

    init {

        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val lblTitle = JLabel("Enter Shift Details")

        val txtCashier = JTextField()

        val txtCashFund = JFormattedTextField()
        txtCashFund.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("#,##0.00")))
        txtCashFund.horizontalAlignment = JTextField.RIGHT
        txtCashFund.value = 0.0

        val btnOK = JButton("OK")
        btnOK.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOK.addActionListener {
            result.openShift = true
            result.cashier = txtCashier.text
            result.cashFund = BigDecimal((txtCashFund.value).toString())
            isVisible = false
            dispose()
        }

        val btnCancel = JButton("Cancel")
        btnCancel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnCancel.addActionListener {
            result.openShift = false
            isVisible = false
            dispose()
        }

        txtCashier.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Cashier")
        txtCashFund.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Cash Fund")

        panel.add(lblTitle)
        panel.add(JLabel("Cashier"), "gapy 8")
        panel.add(txtCashier)
        panel.add(JLabel("Cash Fund"), "gapy 8")
        panel.add(txtCashFund)
        panel.add(btnOK, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)
//        isVisible = true

    }

    fun showDialog(): OpenShiftDto {
        isVisible = true
        return result;
    }

}