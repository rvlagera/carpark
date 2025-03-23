package dev.themobileapps.cp3.pos.config

import dev.themobileapps.cp3.core.dto.SerialPortDto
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
    lateinit var openCashDrawer: String
    var withCustomerDisplay: Boolean = false
    var customerDisplaySize: Int = 0
    lateinit var welcomeDisplay1: String
    lateinit var welcomeDisplay2: String
    lateinit var thankYouDisplay1: String
    lateinit var thankYouDisplay2: String
    var transactionDayMaxHours: Int = 0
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
    lateinit var databaseBackupCommand: String
    lateinit var templateFolder: String
    lateinit var issueTicketTemplate: String
    lateinit var eReportFolder: String
    lateinit var scannerPort: SerialPortDto
    lateinit var displayPort: SerialPortDto
    var user: String = ""

    override fun toString(): String {
        return "AppProperties(appTitle='$appTitle', terminal='$terminal', user='$user', scannerPort=$scannerPort), displayPort=$displayPort)"
    }

}