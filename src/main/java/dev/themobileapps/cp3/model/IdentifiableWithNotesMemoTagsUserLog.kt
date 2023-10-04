package dev.themobileapps.cp3.model

import org.openxava.annotations.Hidden
import org.openxava.annotations.ReadOnly
import org.openxava.annotations.Stereotype
import org.openxava.util.Users
import java.util.Date
import javax.persistence.Column
import javax.persistence.GeneratedValue
import javax.persistence.GenerationType
import javax.persistence.Id
import javax.persistence.MappedSuperclass
import javax.persistence.PrePersist
import javax.persistence.PreUpdate

@MappedSuperclass
open class IdentifiableWithNotesMemoTagsUserLog {

    @Id
    @Hidden
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @Column(columnDefinition = "text")
    @Stereotype("MEMO")
    var notes: String? = null

    var tags: String? = null

    @Column(name = "created_by")
    @ReadOnly
    var createdBy: String? = null

    @Column(name = "date_created")
    @ReadOnly
    @Stereotype("DATETIME")
    var dateCreated: Date? = null

    @Column(name = "updated_by")
    @ReadOnly
    var updatedBy: String? = null

    @Column(name = "date_updated")
    @ReadOnly
    @Stereotype("DATETIME")
    var dateUpdated: Date? = null

    @PrePersist
    fun recordCreated() {
        var currentUser = Users.getCurrentUserInfo()?.email
        if (currentUser.isNullOrBlank()) {
            currentUser = Users.getCurrent()
        }
        val now = Date()
        this.createdBy = currentUser
        this.dateCreated = now
        this.updatedBy = currentUser
        this.dateUpdated = now
    }

    @PreUpdate
    fun recordUpdated() {
        var currentUser = Users.getCurrentUserInfo()?.email
        if (currentUser.isNullOrBlank()) {
            currentUser = Users.getCurrent()
        }
        val now = Date()
        this.updatedBy = currentUser
        this.dateUpdated = now
    }

}