package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.pos.dto.PosInfoDto
import net.miginfocom.swing.MigLayout
import javax.swing.JFrame
import javax.swing.JPanel

abstract class ParentPosView {
    abstract var frame: JFrame
    abstract var panel: JPanel
    abstract var posInfo: PosInfoDto

    abstract var transaction: RetailTransaction?

//    protected fun setupBasePanel() {
//        panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,300:330"))
//        panel.putClientProperty(
//            FlatClientProperties.STYLE,
//            "arc:20;" +
//                    "[light]background:darken(@background,3%);" +
//                    "[dark]background:lighten(@background,3%);"
//        )
//    }

    abstract fun updateDisplay()
}