package dev.themobileapps.cp3.scanner.config

import dev.themobileapps.cp3.core.dto.SerialPortDto
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "scanner")
class AppProperties {
    lateinit var appTitle: String
    lateinit var displaySize: String
    var serialPortDelay: Int = 0
    var processTimeout: Int = 0
    lateinit var terminal: String
    lateinit var mainVideo: String
    lateinit var voicePrompt1: String
    lateinit var voicePrompt2: String
    var voicePromptVolume: Int = 0
    var paymentGracePeriod: Int = 0
    lateinit var relayRequestFolder: String
    var relayNo: Int = 0
    var relayActiveDuration: Int = 0
    var takeSnapshot: Boolean = false
    lateinit var snapshotImageFolder: String
    lateinit var curlCommand: String
    lateinit var ipCameraType1: String
    lateinit var ipCameraAddress1: String
    lateinit var ipCameraUsername1: String
    lateinit var ipCameraPassword1: String
    var dualCamera: Boolean = false
    lateinit var ipCameraType2: String
    lateinit var ipCameraAddress2: String
    lateinit var ipCameraUsername2: String
    lateinit var ipCameraPassword2: String
    lateinit var scannerPort: SerialPortDto

    override fun toString(): String {
        return "AppProperties(appTitle='$appTitle', serialPortDelay=$serialPortDelay, processTimeout=$processTimeout, terminal='$terminal', mainVideo='$mainVideo', voicePrompt1='$voicePrompt1', relayRequestFolder='$relayRequestFolder', relayNo=$relayNo, relayActiveDuration=$relayActiveDuration, takeSnapshot=$takeSnapshot, snapshotImageFolder='$snapshotImageFolder', curlCommand='$curlCommand', ipCameraType1='$ipCameraType1', ipCameraAddress1='$ipCameraAddress1', ipCameraUsername1='$ipCameraUsername1', ipCameraPassword1='$ipCameraPassword1', dualCamera=$dualCamera, ipCameraType2='$ipCameraType2', ipCameraAddress2='$ipCameraAddress2', ipCameraUsername2='$ipCameraUsername2', ipCameraPassword2='$ipCameraPassword2', serialPort=$scannerPort)"
    }


}

