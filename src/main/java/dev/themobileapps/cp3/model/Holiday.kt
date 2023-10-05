package dev.themobileapps.cp3.model

import org.openxava.annotations.Required
import org.openxava.annotations.View
import java.util.Date
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Table
import javax.persistence.Temporal
import javax.persistence.TemporalType

@Entity
@Table(name = "holiday")
@View(members = "#holiday; description; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; ")
class Holiday : IdentifiableWithNotesTagsUserLog() {

    @Column(unique = true, nullable = false)
    @Required
    @Temporal(TemporalType.DATE)
    var holiday: Date? = null

    @Column(nullable = false)
    @Required
    var description: String? = null

}