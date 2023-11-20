package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.dto.ReprintVoidDto
import net.miginfocom.swing.MigLayout
import javax.swing.*

class ReprintVoidView(frame: JFrame, title: String) : JDialog(frame, title) {

    var result = ReprintVoidDto()

    init {

        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val lblTitle = JLabel("Reprint Void")

        val txtOrNo = JTextField()
        txtOrNo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter O.R. Number")

        val btnOk = JButton("Reprint Void")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            result.orNo = txtOrNo.text
            isVisible = false
            dispose()
        }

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

        panel.add(lblTitle)
        panel.add(JLabel("O.R. No."), "gapy 8")
        panel.add(txtOrNo)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): ReprintVoidDto {
        isVisible = true
        return result;
    }
}