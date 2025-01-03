package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.dto.DiscountInfoDto
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import javax.swing.*

class DiscountInfoView(frame: JFrame, title: String, request: DiscountInfoDto) : JDialog(frame, title) {

    var result = DiscountInfoDto()

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties

    init {

        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

//        val txtDiscountType = JTextField()
//        txtDiscountType.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Discount Info")
//        if (request.discountType.isNotBlank()) txtDiscountType.text = request.discountType

        val discountTypes = arrayOf(properties.noDiscount, properties.scDiscount, properties.pwdDiscount)
        val cbDiscountType = JComboBox(discountTypes)
        cbDiscountType.selectedIndex = discountTypes.indexOf(request.discountType)

        val txtDiscountName = JTextField()
        txtDiscountName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Discount Name")
        if (request.discountName.isNotBlank()) txtDiscountName.text = request.discountName

        val txtDiscountNo = JTextField()
        txtDiscountNo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Discount No.")
        if (request.discountNo.isNotBlank()) txtDiscountNo.text = request.discountNo

        val btnOk = JButton("Update")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            if (cbDiscountType.selectedItem != null) {
                result.discountType = cbDiscountType.selectedItem.toString()
            }
            if (result.discountType == properties.noDiscount) {
                result.discountName =  ""
                result.discountNo = ""
            } else {
                result.discountName = txtDiscountName.text
                result.discountNo = txtDiscountNo.text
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

        panel.add(JLabel("Discount Type"), "gapy 8")
        panel.add(cbDiscountType)
        panel.add(JLabel("Discount Name"), "gapy 8")
        panel.add(txtDiscountName)
        panel.add(JLabel("Discount No."), "gapy 8")
        panel.add(txtDiscountNo)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): DiscountInfoDto {
        isVisible = true
        return result;
    }
}