package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.utility.getCurrentUser
import org.openxava.annotations.*
import org.openxava.jpa.XPersistence
import javax.persistence.*

@Entity
@Table(name = "system_parameter")
@View(members = "#key; appliesTo; value; description; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; " )
@Tab(properties = "key, appliesTo, value, description, tags",
    defaultOrder = "\${key}, \${appliesTo}")
class SystemParameter : IdentifiableWithNotesTagsUserLog() {

    @Column(length = 250, nullable = false)
    @Required
    var key: String? = null

    @Column(name = "applies_to", length = 50, nullable = false)
    @DefaultValueCalculator(value = DefaultValueCalculator::class,
        properties = arrayOf(PropertyValue(name = "fieldName",
            value = "SystemParameter.appliesTo")))
    var appliesTo: String? = null

    @Column(columnDefinition = "text")
    @Stereotype("MEMO")
    @Required
    var value: String? = null

    var description: String? = null


}