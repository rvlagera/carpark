package dev.themobileapps.cp3.model

import org.openxava.annotations.DefaultValueCalculator
import org.openxava.annotations.Required
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import org.openxava.calculators.TrueCalculator
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Table

@Entity
@Table(name = "retail_parker_type")
@View(members = "#code; active; description; ")
@View(name = "Standard", members = "#code; active; description; " +
        "tags; createdBy, dateCreated; updatedBy, dateUpdated; " +
        "notes { notes }; ")
@Tab(properties = "code, active, description, tags",
    defaultOrder = "${"$"}{code}")
class RetailParkerType : IdentifiableWithNotesMemoTagsUserLog() {

    @Column(nullable = false, length = 20, unique = true)
    @Required
    var code: String? = null

    @Column(nullable = false)
    @DefaultValueCalculator(TrueCalculator::class)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

}