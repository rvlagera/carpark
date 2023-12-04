package dev.themobileapps.cp3.pos.view

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.PosController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import net.miginfocom.swing.MigLayout
import java.awt.Color
import javax.swing.*

class PosView {

    lateinit var frame: JFrame

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("posController") as PosController

    init {
        frame = JFrame("${properties.appTitle} - POS")

        val menubar = JMenuBar()
        val actionMenu = JMenu("Action")
        val mniHome = JMenuItem("Home")
        val mniLostCard = JMenuItem("Lost Ticket")
        val mniCar = JMenuItem("Car")
        val mniMotorcycle = JMenuItem("Motorcycle")
        val mniDelivery = JMenuItem("Delivery")
        actionMenu.add(mniHome)
        actionMenu.add(mniLostCard)
        actionMenu.add(mniCar)
        actionMenu.add(mniMotorcycle)
        actionMenu.add(mniDelivery)

        val reportMenu = JMenu("Report")
        val shortcutMenu = JMenu("Shortcut")
        menubar.add(actionMenu)
        menubar.add(reportMenu)
        menubar.add(shortcutMenu)
        frame.jMenuBar = menubar

        val mainPanel = JPanel(
            MigLayout(
                "ins 0, fill",
                "[20%]0[1]0[80%]",
                "[]")
        )
        mainPanel.background = Color.GRAY

        val panelLeft = JPanel(
            MigLayout("ins 0",
            "[]",
            "[15%]0[]0[25%]0[]0[60%]")
        )
//    panelLeft.putClientProperty(
//        FlatClientProperties.STYLE, "font: +1"
//    )
//    panelLeft.background = Color.GREEN
//    panelLeft.add(JLabel("Panel Left"), "")

        val panelL1 = JPanel(MigLayout())
//    panelL1.background = Color.WHITE

        val panelL2 = JPanel(
            MigLayout("",
            "[25%][75%]",
            "[20][20][20][20][20]")
        )
//    panelL2.putClientProperty(
//        FlatClientProperties.STYLE, "font: +1")
//    panelL2.background = Color.GRAY
        panelL2.add(JLabel("Status:"), "cell 0 0, right")
        panelL2.add(JLabel("<status>"), "cell 1 0, grow")
        panelL2.add(JLabel("Terminal:"), "cell 0 1, right")
        panelL2.add(JLabel("<terminal>"), "cell 1 1, grow")
        panelL2.add(JLabel("User:"), "cell 0 2, right")
        panelL2.add(JLabel("<user>"), "cell 1 2, grow")
        panelL2.add(JLabel("Date/Time:"), "cell 0 3, right")
        panelL2.add(JLabel("<date/time>"), "cell 1 3, grow")


        val panelL3 = JPanel(
            MigLayout("",
            "[][][]",
            "[25][25][25][25][25][25][25][25][25][25][25]")
        )
//    panelL3.background = Color.YELLOW
        panelL3.add(JButton("F1 - Home/Esc"), "cell 0 0, grow")
        panelL3.add(JButton("Close"), "cell 1 0, grow")
        panelL3.add(JButton("F2 - Lost Ticket"), "cell 2 0, grow")
        panelL3.add(JButton("Enter"), "cell 0 1, span, grow")
        panelL3.add(JButton("F3 - Car"), "cell 0 2, grow")
        panelL3.add(JButton("F4 - Motorcycle"), "cell 1 2, grow")
        panelL3.add(JButton("F5 - Deliver"), "cell 2 2, grow")
        panelL3.add(JButton("Parker Type"), "cell 0 3, span, grow")
        panelL3.add(JButton("F6 - Re-take Photo"), "cell 0 5, span, grow")
        panelL3.add(JButton("F8 - Complimentary Parking"), "cell 0 6, span, grow")
        panelL3.add(JButton("F11 - Reprint Receipt"), "cell 0 7, span, grow")
        panelL3.add(JButton("F12 - Void Receipt"), "cell 0 8, span, grow")
        panelL3.add(JButton("TO EXIT"), "cell 0 10, span, grow")

        panelLeft.add(panelL1, "w 100%, h 100%, cell 0 0")
        panelLeft.add(JSeparator(), "w 100%, cell 0 1")
        panelLeft.add(panelL2, "w 100%, h 100%, cell 0 2")
        panelLeft.add(JSeparator(), "w 100%, cell 0 3")
        panelLeft.add(panelL3, "w 100%, h 100%, cell 0 4")

        val panelRight = JPanel(
            MigLayout("ins 0",
            "[]",
            "[15%]0[]0[65%]0[]0[20%]")
        )
//    panelRight.background = Color.BLUE
//    panelRight.add(JLabel("Panel Right"), "")

        val panelR1 = JPanel(MigLayout())
//    panelR1.background = Color.MAGENTA

        val panelR2 = JPanel(
            MigLayout("",
            "[18%][30%]2%[18%][30%]",
            "[20][20][20][20][20][20][20][20][20][20][20][20]")
        )
//    panelR2.background = Color.ORANGE
        panelR2.add(JLabel("Card UID:"), "cell 0 0, right")
        panelR2.add(JLabel("<card uid>"), "cell 1 0, grow")
        panelR2.add(JLabel("Entry Date/Time:"), "cell 0 1, right")
        panelR2.add(JLabel("<entry date/timel>"), "cell 1 1, grow")
        panelR2.add(JLabel("Exit Date/Time:"), "cell 2 1, right")
        panelR2.add(JLabel("<exit date/time>"), "cell 3 1, grow")
        panelR2.add(JLabel("Duration:"), "cell 0 2, right")
        panelR2.add(JLabel("<duration>"), "cell 1 2, grow")
        panelR2.add(JLabel("Grace Period:"), "cell 2 2, right")
        panelR2.add(JLabel("<grace period>"), "cell 3 2, grow")

        val panelR3 = JPanel(MigLayout())
//    panelR3.background = Color.PINK

        panelRight.add(panelR1, "w 100%, h 100%, cell 0 0")
        panelRight.add(JSeparator(), "w 100%, cell 0 1")
        panelRight.add(panelR2, "w 100%, h 100%, cell 0 2")
        panelRight.add(JSeparator(), "w 100%, cell 0 3")
        panelRight.add(panelR3, "w 100%, h 100%, cell 0 4")

        mainPanel.add(panelLeft, "cell 0 0, w 100%, h 100%")
        mainPanel.add(JSeparator(), "cell 1 0")
//    mainPanel.add(JPanel(), "cell 1 0")
        mainPanel.add(panelRight, "cell 2 0, w 100%, h 100%")

        frame.add(mainPanel)

        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(1300, 750)
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}