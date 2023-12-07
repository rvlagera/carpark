package dev.themobileapps.cp3.scanner.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.scanner.config.AppProperties
import dev.themobileapps.cp3.scanner.controller.ScannerController
import dev.themobileapps.cp3.scanner.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.component.EmbeddedMediaPlayerComponent
import java.awt.BorderLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel

class ScannerView {

    lateinit var frame: JFrame
    lateinit var framePanel: JPanel
    lateinit var topPanel: JPanel
    lateinit var centerPanel: JPanel
    lateinit var bottomPanel: JPanel
    lateinit var topLabel: JLabel
    lateinit var bottomLabel: JLabel
    lateinit var audioPlayer: EmbeddedMediaPlayerComponent
    lateinit var videoPlayer: EmbeddedMediaPlayerComponent
    var paused = false

    private val properties: AppProperties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("scannerController") as ScannerController

    init {
        CoroutineScope(Dispatchers.Swing).launch {
            println(Thread.currentThread().name)

            frame = JFrame()
            frame.title = properties.appTitle
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false
            val (width, height) = properties.displaySize.split(",")
            frame.setSize(width.toInt(), height.toInt())
            frame.setLocationRelativeTo(null)

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    audioPlayer.release()
                    videoPlayer.release()
                    frame.dispose()
                }
            })

            framePanel = JPanel()
            frame.add(framePanel)
//            frame.layout = BorderLayout(10, 10)

            audioPlayer = EmbeddedMediaPlayerComponent()
            audioPlayer.mediaPlayer().events().addMediaPlayerEventListener(object : MediaPlayerEventAdapter() {
                override fun finished(mediaPlayer: MediaPlayer) {
                    videoPlayer.mediaPlayer().controls().play()
                    paused = false
                }
            })
            videoPlayer = EmbeddedMediaPlayerComponent()

            framePanel = JPanel(MigLayout("fill"))

            topPanel = JPanel(MigLayout("fill"))
            topLabel = JLabel()
            topLabel.putClientProperty(FlatClientProperties.STYLE, "font:bold +10")
            topLabel.text = "Scan the QR Code in your receipt!"
            topPanel.add(topLabel, "span, align center")
            topPanel.add(audioPlayer)

            centerPanel = JPanel()
            centerPanel.layout = BorderLayout()
            centerPanel.add(videoPlayer)

            bottomPanel = JPanel(MigLayout("fill"))
            bottomLabel = JLabel()
            bottomLabel.text = "Have a nice day."
            bottomPanel.add(bottomLabel, "span, align center")

            framePanel.add(topPanel, "dock north")
            framePanel.add(centerPanel, "dock center")
            framePanel.add(bottomPanel, "dock south")

            frame.add(framePanel)
            frame.isVisible = true

            videoPlayer.mediaPlayer().controls().repeat = true
            videoPlayer.mediaPlayer().media().play(properties.mainVideo)

            CoroutineScope(Dispatchers.Default).launch {
                controller.process(this@ScannerView)
            }
        }

    }

    fun playAudio1() {
        CoroutineScope(Dispatchers.Swing).launch {
            videoPlayer.mediaPlayer().controls().pause()
            audioPlayer.mediaPlayer().audio().setVolume(properties.voicePromptVolume)
            audioPlayer.mediaPlayer().media().play(properties.voicePrompt1)
            paused = true
        }
    }

    fun playAudio2() {
        CoroutineScope(Dispatchers.Swing).launch {
            videoPlayer.mediaPlayer().controls().pause()
            audioPlayer.mediaPlayer().audio().setVolume(properties.voicePromptVolume)
            audioPlayer.mediaPlayer().media().play(properties.voicePrompt2)
            paused = true
        }
    }
}