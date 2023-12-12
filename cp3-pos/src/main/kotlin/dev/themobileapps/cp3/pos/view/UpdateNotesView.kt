package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.dto.UpdateNotesDto
import net.miginfocom.swing.MigLayout
import javax.swing.*

class UpdateNotesView(frame: JFrame, title: String, notes: String?) : JDialog(frame, title)  {

    var result = UpdateNotesDto()

    init {
        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val txtNotes = JTextField()
        txtNotes.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter notes")
        if (notes.isNullOrBlank()) {
            txtNotes.text = notes
        }

        val btnOk = JButton("Reprint O.R.")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            result.notes = txtNotes.text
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

        panel.add(JLabel("O.R. No."), "gapy 8")
        panel.add(txtNotes)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): UpdateNotesDto {
        isVisible = true
        return result;
    }
}