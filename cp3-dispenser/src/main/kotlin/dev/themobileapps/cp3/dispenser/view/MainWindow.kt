package dev.themobileapps.cp3.dispenser.view

import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.config.ApplicationContextProvider
import dev.themobileapps.cp3.dispenser.controller.DispenserController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.component.EmbeddedMediaPlayerComponent
import java.awt.BorderLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.JFrame
import javax.swing.JPanel
import kotlin.system.exitProcess

class MainWindow {

    var frame = JFrame()
    val topPanel = JPanel()
    val mainPanel = JPanel()
    var audioPlayer = EmbeddedMediaPlayerComponent()
    val videoPlayer = EmbeddedMediaPlayerComponent()
    var paused = false
    lateinit var properties: AppProperties

    init {
        properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
        CoroutineScope(Dispatchers.Swing).launch {

            println(Thread.currentThread().name)
            frame.title = "CarPark v3 - Dispenser"
            frame.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            frame.isResizable = false
            frame.setSize(1366, 768)
            frame.setLocationRelativeTo(null)

            frame.layout = BorderLayout(10, 10)

            frame.addWindowListener(object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) {
                    audioPlayer.release()
                    videoPlayer.release()
                    exitProcess(0)
                }
            })

            audioPlayer = EmbeddedMediaPlayerComponent()
            audioPlayer.mediaPlayer().events().addMediaPlayerEventListener(object : MediaPlayerEventAdapter() {
                override fun finished(mediaPlayer: MediaPlayer) {
                    videoPlayer.mediaPlayer().controls().play()
                    paused = false
                }
            })

            topPanel.add(audioPlayer)
            mainPanel.layout = BorderLayout()
            mainPanel.add(videoPlayer, BorderLayout.CENTER)

            frame.add(topPanel, BorderLayout.NORTH)
            frame.add(mainPanel, BorderLayout.CENTER)

            frame.isVisible = true

            videoPlayer.mediaPlayer().controls().repeat = true
            videoPlayer.mediaPlayer().media().play(properties.mainVideo)

        }

        val dispenserController = ApplicationContextProvider.getBean("dispenserController") as DispenserController
        CoroutineScope(Dispatchers.Default).launch {
            dispenserController.process(this@MainWindow)
        }

    }

    fun playAudio() {
        CoroutineScope(Dispatchers.Swing).launch {
            videoPlayer.mediaPlayer().controls().pause()
            audioPlayer.mediaPlayer().audio().setVolume(70 )
            audioPlayer.mediaPlayer().media().play(properties.voicePrompt1)
            paused = true
        }
    }
}