package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import net.miginfocom.swing.MigLayout
import java.awt.Image
import javax.swing.*

class ZoomSnapshotView(frame: JFrame, title: String, image: ByteArray) : JDialog(frame, title)  {

    init {
        val panel = JPanel(MigLayout("wrap,fillx,insets 20 20 20 20", "fill,770:800"))
        panel.putClientProperty(
            FlatClientProperties.STYLE, "" +
                    "arc:20;" +
                    "[light]background:darken(@background,3%);" +
                    "[dark]background:lighten(@background,3%);")

        val lblEntry = JLabel()
        lblEntry.icon = ImageIcon(ImageIcon(image).image
            .getScaledInstance(1000, 560, Image.SCALE_DEFAULT))
        lblEntry.horizontalAlignment = JLabel.CENTER
        panel.add(lblEntry, "grow, align center")

        add(panel)
        pack()
        setLocationRelativeTo(null)
    }

    fun showDialog(){
        isVisible = true
    }

}