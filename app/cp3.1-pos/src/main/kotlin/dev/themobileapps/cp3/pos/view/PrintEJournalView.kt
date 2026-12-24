package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.dto.PrintEJournalDto
import net.miginfocom.swing.MigLayout
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import javax.swing.*
import javax.swing.text.DefaultFormatterFactory
import javax.swing.text.NumberFormatter

class PrintEJournalView(frame: JFrame, title: String) : JDialog(frame, title) {

    var result = PrintEJournalDto()

    init {
        val panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,160:190"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val lblTitle = JLabel("Print E-Journal")

        val txtTransactionDay = JFormattedTextField()
        txtTransactionDay.formatterFactory = DefaultFormatterFactory(NumberFormatter(DecimalFormat("MM/dd/yyyy")))
        txtTransactionDay.value = Date()
        txtTransactionDay.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "MM/DD/YYYY")

        val btnOk = JButton("Print E-Journal")
        btnOk.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
        btnOk.addActionListener {
            result.proceed = true
            result.transactionDay = LocalDate.parse(txtTransactionDay.value.toString(), DateTimeFormatter.ofPattern("MM/dd/yyyy"))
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
        panel.add(JLabel("Transaction Day"), "gapy 8")
        panel.add(txtTransactionDay)
        panel.add(btnOk, "split")
        panel.add(btnCancel, "gapy 25")

        add(panel)
        pack()
        setLocationRelativeTo(null)

    }

    fun showDialog(): PrintEJournalDto {
        isVisible = true
        return result;
    }
}