package dev.themobileapps.cp3.utility

import org.openxava.util.Users

class Common {
    fun getCurrentUser(): String {
        var currentUser = Users.getCurrentUserInfo()?.email
        if (currentUser.isNullOrBlank()) {
            return Users.getCurrent()
        } else {
            return currentUser
        }
    }
}