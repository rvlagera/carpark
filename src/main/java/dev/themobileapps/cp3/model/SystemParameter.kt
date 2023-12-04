package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.calculator.DefaultFieldValueCalculator
import org.openxava.annotations.*
import org.openxava.calculators.StringCalculator
import javax.persistence.*

@Entity
@Table(name = "system_parameter",
    indexes = arrayOf(Index(columnList = "key, applies_to", unique = true)))
@View(members = "#key; appliesTo; value; description; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; " )
@Tab(properties = "key, appliesTo, value, description, tags",
    defaultOrder = "\${key}, \${appliesTo}")
class SystemParameter : IdentifiableWithNotesTagsUserLog() {

    @Column(length = 100, nullable = false)
    @Required
    var key: String? = null

    @Column(name = "applies_to", length = 50, nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "*")])
    @Required
    var appliesTo: String? = null

    @Column(nullable = false, columnDefinition = "text")
    @Stereotype("MEMO")
    @Required
    var value: String? = null

    var description: String? = null

}