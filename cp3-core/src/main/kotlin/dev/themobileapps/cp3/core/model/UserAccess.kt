package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.enums.UserType
import dev.themobileapps.cp3.core.model.IdentifiableWithNotesTagsUserLog
import jakarta.persistence.*

@Entity
@Table(name = "user_access")
class UserAccess : IdentifiableWithNotesTagsUserLog() {

    @Column(nullable = false, length = 50, unique = true)
    var username: String? = null

    @Column(nullable = false, length = 50)
    var password: String? = null

    @Column(nullable = false)
    var active: Boolean? = null

    @Column(name = "user_type", nullable = false)
    @Enumerated(EnumType.STRING)
    var userType: UserType? = null

    @Column(name = "first_name", length = 50, nullable = false)
    var firstName: String? = null

    @Column(name = "last_name", length = 50, nullable = false)
    var lastName: String? = null

}