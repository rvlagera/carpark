package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.PaymentTypeViewController
import dev.themobileapps.cp3.pos.dto.PaymentTypeDto
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import javax.swing.*

class PaymentTypeView(frame: JFrame, title: String, request: PaymentTypeDto) : JDialog(frame, title) {
    var result = PaymentTypeDto()

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("paymentTypeViewController") as PaymentTypeViewController

    init {

        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val paymentTypes = controller.getPaymentTypeCodes()

        val cbPaymentType = JComboBox(paymentTypes)
        cbPaymentType.selectedIndex = paymentTypes.indexOf(request.paymentType)

        val txtRefNo = JTextField()
        txtRefNo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Reference Number")
        if (request.refNo.isNotBlank()) txtRefNo.text = request.refNo

        val btnOk = JButton("Update")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            if (cbPaymentType.selectedItem != null) {
                result.paymentType = cbPaymentType.selectedItem?.toString() ?: ""
                result.refNo = txtRefNo.text ?: ""
            }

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

        panel.add(JLabel("Payment Type"), "gapy 8")
        panel.add(cbPaymentType)
        panel.add(JLabel("Reference No."), "gapy 8")
        panel.add(txtRefNo)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)
    }

    fun showDialog(): PaymentTypeDto {
        isVisible = true
        return result;
    }

}