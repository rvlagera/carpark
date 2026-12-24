package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.dto.ComplimentaryDto
import net.miginfocom.swing.MigLayout
import javax.swing.*

class ComplimentaryView(frame: JFrame, title: String) : JDialog(frame, title) {

    var result = ComplimentaryDto()

    init {

        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val txtComplimentaryNo = JTextField()
        txtComplimentaryNo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter Complimentary No.")

        val btnOk = JButton("OK")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            result.complimentaryNo = txtComplimentaryNo.text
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

        panel.add(JLabel("Complimentry No."), "gapy 8")
        panel.add(txtComplimentaryNo)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): ComplimentaryDto {
        isVisible = true
        return result;
    }
}