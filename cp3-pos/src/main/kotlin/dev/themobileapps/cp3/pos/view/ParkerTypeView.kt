package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.ParkerTypeViewController
import dev.themobileapps.cp3.pos.dto.ParkerTypeDto
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import javax.swing.*

class ParkerTypeView(frame: JFrame, title: String, request: ParkerTypeDto) : JDialog(frame, title) {
    var result = ParkerTypeDto()

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("parkerTypeViewController") as ParkerTypeViewController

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

        val parkerTypes = controller.getParkerTypeCodes()

        val cbParkerType = JComboBox(parkerTypes)
        cbParkerType.selectedIndex = parkerTypes.indexOf(request.parkerType)

        val txtParameter = JTextField()
        txtParameter.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter additional parameter")
        if (request.parameter.isNotBlank()) txtParameter.text = request.parameter

        val btnOk = JButton("Update")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            if (cbParkerType.selectedItem != null) {
                result.parkerType = cbParkerType.selectedItem?.toString() ?: ""
            }
            result.parameter =  txtParameter.text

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

        panel.add(JLabel("Parker Type"), "gapy 8")
        panel.add(cbParkerType)
        panel.add(JLabel("Parameter (add / fix)"), "gapy 8")
        panel.add(txtParameter)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): ParkerTypeDto {
        isVisible = true
        return result;
    }

}