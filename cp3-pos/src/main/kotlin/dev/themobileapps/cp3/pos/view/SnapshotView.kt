package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.SnapshotController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import java.awt.Dialog
import java.awt.Image
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.event.MouseListener
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.*

class SnapshotView(view: OffsitePosView) {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var txtPlateNo: JTextField
    lateinit var lblEntry1: JLabel
    lateinit var lblEntry2: JLabel
    lateinit var lblExit1: JLabel
    lateinit var lblExit2: JLabel
    lateinit var btnNext: JButton
    lateinit var btnCancel: JButton
    lateinit var parentView: OffsitePosView

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("snapshotController") as SnapshotController

    init {
        parentView = view

        CoroutineScope(Dispatchers.Swing).launch {
            parentView.frame.isEnabled = false

            frame = JFrame()
            frame.title = "${properties.appTitle} - Verify Snapshot"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    controller.cancelTransaction(this@SnapshotView, parentView)
                }
            })

            panel = JPanel(MigLayout("wrap,fillx,insets 20 35 25 35", "fill,300:330"))
            panel.putClientProperty(
                FlatClientProperties.STYLE,
                "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            btnNext = JButton("Next")
            btnNext.putClientProperty(
                FlatClientProperties.STYLE, "" +
                    "[light]background:darken(@background,10%);" +
                    "[dark]background:lighten(@background,10%);")
            btnNext.addActionListener {
                controller.nextStage(this@SnapshotView, parentView)
            }
            btnNext.multiClickThreshhold = 1000

            btnCancel = JButton("Cancel")
            btnCancel.putClientProperty(
                FlatClientProperties.STYLE,
                "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnCancel.addActionListener {
                controller.cancelTransaction(this@SnapshotView, parentView)
            }
            btnCancel.multiClickThreshhold = 1000

            txtPlateNo = JTextField()
            lblEntry1 = JLabel("Entry 1")
            lblEntry2 = JLabel("Entry 2")
            lblExit1 = JLabel("Exit 1")
            lblExit2 = JLabel("Exit 2")

            val transaction = parentView.posInfo.transaction
            if (transaction != null) {
                txtPlateNo.text = transaction.plateNo
                panel.add(JLabel("Plate No."), "gapy 8")
                panel.add(txtPlateNo)
            }

            if (transaction!!.snapshot != null) {
                val snapshot = controller.getRetailSnapshot(transaction!!.snapshot!!.id!!)
                if (snapshot != null) {
                    if (snapshot.entryImage1 != null) {
                        lblEntry1.icon = ImageIcon(ImageIcon(snapshot.entryImage1).image
                            .getScaledInstance(400, 225, Image.SCALE_DEFAULT))
                        lblEntry1.verticalTextPosition = JLabel.TOP
                        lblEntry1.horizontalTextPosition = JLabel.CENTER
                        lblEntry1.horizontalAlignment = JLabel.CENTER
                        panel.add(lblEntry1, "grow, align center")
                        lblEntry1.addMouseListener(object :MouseAdapter() {
                            override fun mouseClicked(e: MouseEvent) {
                                println("mouse clicked")
                                val zoomSnapshotView = ZoomSnapshotView(frame, "Entry 1", snapshot.entryImage1!!)
                                zoomSnapshotView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
                                zoomSnapshotView.showDialog()
                            }
                        })
                    }
                    if (snapshot.exitImage1 != null) {
                        lblExit1.icon = ImageIcon(ImageIcon(snapshot.exitImage1).image
                            .getScaledInstance(400, 225, Image.SCALE_DEFAULT))
                        lblExit1.verticalTextPosition = JLabel.TOP
                        lblExit1.horizontalTextPosition = JLabel.CENTER
                        lblExit1.horizontalAlignment = JLabel.CENTER
                        panel.add(lblExit1, "grow, align center")
                        lblExit1.addMouseListener(object :MouseAdapter() {
                            override fun mouseClicked(e: MouseEvent) {
                                println("mouse clicked")
                                val zoomSnapshotView = ZoomSnapshotView(frame, "Exit 1", snapshot.exitImage1!!)
                                zoomSnapshotView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
                                zoomSnapshotView.showDialog()
                            }
                        })
                    }
                    if (snapshot.entryImage2 != null) {
                        lblEntry2.icon = ImageIcon(ImageIcon(snapshot.entryImage2).image
                            .getScaledInstance(400, 225, Image.SCALE_DEFAULT))
                        lblEntry2.verticalTextPosition = JLabel.TOP
                        lblEntry2.horizontalTextPosition = JLabel.CENTER
                        lblEntry2.horizontalAlignment = JLabel.CENTER
                        panel.add(lblEntry2, "grow, align center")
                        lblEntry2.addMouseListener(object :MouseAdapter() {
                            override fun mouseClicked(e: MouseEvent) {
                                println("mouse clicked")
                                val zoomSnapshotView = ZoomSnapshotView(frame, "Entry 2", snapshot.entryImage2!!)
                                zoomSnapshotView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
                                zoomSnapshotView.showDialog()
                            }
                        })
                    }
                    if (snapshot.exitImage2 != null) {
                        lblExit2.icon = ImageIcon(ImageIcon(snapshot.exitImage2).image
                            .getScaledInstance(400, 225, Image.SCALE_DEFAULT))
                        lblExit2.verticalTextPosition = JLabel.TOP
                        lblExit2.horizontalTextPosition = JLabel.CENTER
                        lblExit2.horizontalAlignment = JLabel.CENTER
                        panel.add(lblExit2, "grow, align center")
                        lblExit2.addMouseListener(object :MouseAdapter() {
                            override fun mouseClicked(e: MouseEvent) {
                                println("mouse clicked")
                                val zoomSnapshotView = ZoomSnapshotView(frame, "Exit 2", snapshot.exitImage2!!)
                                zoomSnapshotView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
                                zoomSnapshotView.showDialog()
                            }
                        })
                    }

                } else {
                    JOptionPane.showConfirmDialog(view.frame, "No image available.",
                        "Snapshot", JOptionPane.DEFAULT_OPTION)
                }

            } else {
                JOptionPane.showConfirmDialog(view.frame, "No image available.",
                    "Snapshot", JOptionPane.DEFAULT_OPTION)
            }

            panel.add(btnNext, "gaptop 12, w 48%, split")
            panel.add(btnCancel, "w 48%, wrap")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }
    }

}