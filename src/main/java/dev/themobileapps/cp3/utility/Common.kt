package dev.themobileapps.cp3.utility

import org.openxava.util.Users
import java.text.SimpleDateFormat
import java.util.Date

object Common {

    fun getCurrentUser(): String {
        var currentUser = Users.getCurrentUserInfo()?.email
        if (currentUser.isNullOrBlank()) {
            return Users.getCurrent()
        } else {
            return currentUser
        }
    }

    fun dateToString(date: Date, pattern: String): String {
        return SimpleDateFormat(pattern).format(date)
    }

    fun isWindows(): Boolean {
        return System.getProperty("os.name").lowercase().contains("win")
    }

    fun getSavePath(): String {
        val homePath = StringBuilder()
        if (Common.isWindows()) {
            return System.getenv("USERPROFILE") + "\\Desktop\\GeneratedReports\\"
        } else {
            homePath.append(System.getenv("HOME"))
        }
        return homePath.append("/").toString().replace("\\\\".toRegex(), "/")
    }

}