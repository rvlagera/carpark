package dev.themobileapps.cp3.pos.view

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.OpenShiftController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import javax.swing.JFrame
import javax.swing.JPanel

class OpenShiftView {

    lateinit var frame: JFrame

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("openShiftController") as OpenShiftController

    init {
        frame = JFrame("${properties.appTitle} - Open Shift")

        val panel = JPanel(MigLayout("fill", "[]"))

    }

}