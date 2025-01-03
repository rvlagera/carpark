package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.dto.CustomerInfoDto
import net.miginfocom.swing.MigLayout
import javax.swing.*

class CustomerInfoView(frame: JFrame, title: String, request: CustomerInfoDto) : JDialog(frame, title) {

    var result = CustomerInfoDto()

    init {

        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val txtName = JTextField()
        txtName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Name")
        if (request.name.isNotBlank()) txtName.text = request.name

        val txtAddress = JTextField()
        txtAddress.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Address")
        if (request.address.isNotBlank()) txtAddress.text = request.address

        val txtTinNo = JTextField()
        txtTinNo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter TIN")
        if (request.tinNo.isNotBlank()) txtTinNo.text = request.tinNo

        val txtBusinessStyle = JTextField()
        txtBusinessStyle.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Business Style")
        if (request.businessStyle.isNotBlank()) txtBusinessStyle.text = request.businessStyle

        val btnOk = JButton("Update")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            result.name = txtName.text
            result.address = txtAddress.text
            result.tinNo = txtTinNo.text
            result.businessStyle = txtBusinessStyle.text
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

        panel.add(JLabel("Name"), "gapy 8")
        panel.add(txtName)
        panel.add(JLabel("Address"), "gapy 8")
        panel.add(txtAddress)
        panel.add(JLabel("TIN"), "gapy 8")
        panel.add(txtTinNo)
        panel.add(JLabel("Business Style"), "gapy 8")
        panel.add(txtBusinessStyle)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): CustomerInfoDto {
        isVisible = true
        return result;
    }
}