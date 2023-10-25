package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.UserAccess
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class LoginService @Autowired constructor(
    val userAccessService: UserAccessService
) {

    fun validate(username: String?, password: String?): UserAccess? {
        var result: UserAccess? = null
        if (!username.isNullOrEmpty() && !password.isNullOrEmpty()) {
            val userAccess = userAccessService.getUserAccess(username)
            if (userAccess != null) {
                if (userAccess.password == password) {
                    result = userAccess
                }
            }
        }

        return result
    }
}