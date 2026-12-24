package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.calculator.DefaultFieldValueCalculator
import dev.themobileapps.cp3.enums.UserType
import org.openxava.annotations.*
import org.openxava.calculators.TrueCalculator
import javax.persistence.*

@Entity
@Table(name = "user_access")
@View(members = "#username, password; active; userType; firstName, lastName; ")
@View(name = "Standard", members = "#username, password; active; userType; " +
        "firstName, lastName; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; ")
@Tab(properties = "username, active, userType, firstName, lastName, tags",
    defaultOrder = "\${username}")
class UserAccess : IdentifiableWithNotesTagsUserLog() {

    @Column(nullable = false, length = 50, unique = true)
    @Required
    var username: String? = null

    @Column(nullable = false, length = 50)
    @Required
    @Stereotype("PASSWORD")
    var password: String? = null

    @Column(nullable = false)
    @DefaultValueCalculator(TrueCalculator::class)
    var active: Boolean? = null

    @Column(name = "user_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @DefaultValueCalculator(value = DefaultFieldValueCalculator::class,
        properties = [PropertyValue(name = "fieldName", value = "UserAccess.userType")])
    @Required
    var userType: UserType? = null

    @Column(name = "first_name", length = 50, nullable = false)
    @Required
    var firstName: String? = null

    @Column(name = "last_name", length = 50, nullable = false)
    @Required
    var lastName: String? = null

}