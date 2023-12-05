package dev.themobileapps.cp3.pos.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration
import java.math.BigDecimal

@Configuration
@ConfigurationProperties(prefix = "pos")
class AppProperties {
    lateinit var appTitle: String
    var serialPortDelay: Int = 0
    lateinit var terminal: String
    var validationCodeLen: Int = 0
    lateinit var noDiscount: String
    lateinit var scDiscount: String
    lateinit var pwdDiscount: String
    lateinit var vatRate: BigDecimal
    var lostTicketHours: Int = 0
    var paymentGracePeriod: Int = 0
    lateinit var printerPort: String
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
    lateinit var templateFolder: String
    var user: String = ""
    lateinit var serialPort: SerialPort

    override fun toString(): String {
        return "AppProperties(appTitle='$appTitle', terminal='$terminal', user='$user', serialPort=$serialPort)"
    }

}