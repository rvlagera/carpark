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
    lateinit var cashPayment: String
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
    var relayNoEntry: Int = 0
    var relayNoExit: Int = 0
    var relayActiveDuration: Int = 0
    var takeSnapshot: Boolean = false
    lateinit var snapshotImageFolder: String
    lateinit var curlCommand: String
    lateinit var ipCameraEntryType1: String
    lateinit var ipCameraEntryAddress1: String
    lateinit var ipCameraEntryUsername1: String
    lateinit var ipCameraEntryPassword1: String
    var dualCamera: Boolean = false
    lateinit var ipCameraEntryType2: String
    lateinit var ipCameraEntryAddress2: String
    lateinit var ipCameraEntryUsername2: String
    lateinit var ipCameraEntryPassword2: String
    lateinit var ipCameraExitType1: String
    lateinit var ipCameraExitAddress1: String
    lateinit var ipCameraExitUsername1: String
    lateinit var ipCameraExitPassword1: String
    lateinit var ipCameraExitType2: String
    lateinit var ipCameraExitAddress2: String
    lateinit var ipCameraExitUsername2: String
    lateinit var ipCameraExitPassword2: String
    lateinit var databaseBackupCommand: String
    lateinit var templateFolder: String
    lateinit var issueTicketTemplate: String
    lateinit var eReportFolder: String
    lateinit var scannerPort: SerialPortDto
    lateinit var displayPort: SerialPortDto
    var user: String = ""
    var enabledFeatures: ArrayList<String> = arrayListOf()

    override fun toString(): String {
        return "AppProperties(appTitle='$appTitle', serialPortDelay=$serialPortDelay, terminal='$terminal', validationCodeLen=$validationCodeLen, noDiscount='$noDiscount', scDiscount='$scDiscount', pwdDiscount='$pwdDiscount', cashPayment='$cashPayment', vatRate=$vatRate, lostTicketHours=$lostTicketHours, paymentGracePeriod=$paymentGracePeriod, openCashDrawer='$openCashDrawer', withCustomerDisplay=$withCustomerDisplay, customerDisplaySize=$customerDisplaySize, welcomeDisplay1='$welcomeDisplay1', welcomeDisplay2='$welcomeDisplay2', thankYouDisplay1='$thankYouDisplay1', thankYouDisplay2='$thankYouDisplay2', transactionDayMaxHours=$transactionDayMaxHours, printerPort='$printerPort', relayRequestFolder='$relayRequestFolder', relayNoEntry=$relayNoEntry, relayNoExit=$relayNoExit, relayActiveDuration=$relayActiveDuration, takeSnapshot=$takeSnapshot, snapshotImageFolder='$snapshotImageFolder', curlCommand='$curlCommand', ipCameraEntryType1='$ipCameraEntryType1', ipCameraEntryAddress1='$ipCameraEntryAddress1', ipCameraEntryUsername1='$ipCameraEntryUsername1', ipCameraEntryPassword1='$ipCameraEntryPassword1', dualCamera=$dualCamera, ipCameraEntryType2='$ipCameraEntryType2', ipCameraEntryAddress2='$ipCameraEntryAddress2', ipCameraEntryUsername2='$ipCameraEntryUsername2', ipCameraEntryPassword2='$ipCameraEntryPassword2', ipCameraExitType1='$ipCameraExitType1', ipCameraExitAddress1='$ipCameraExitAddress1', ipCameraExitUsername1='$ipCameraExitUsername1', ipCameraExitPassword1='$ipCameraExitPassword1', ipCameraExitType2='$ipCameraExitType2', ipCameraExitAddress2='$ipCameraExitAddress2', ipCameraExitUsername2='$ipCameraExitUsername2', ipCameraExitPassword2='$ipCameraExitPassword2', databaseBackupCommand='$databaseBackupCommand', templateFolder='$templateFolder', issueTicketTemplate='$issueTicketTemplate', eReportFolder='$eReportFolder', scannerPort=$scannerPort, displayPort=$displayPort, user='$user', enabledFeatures=$enabledFeatures)"
    }

}