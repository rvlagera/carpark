package dev.themobileapps.cp3.model

import org.openxava.annotations.*
import org.openxava.calculators.IntegerCalculator
import org.openxava.calculators.TrueCalculator
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Table

@Entity
@Table(name = "payment_type")
@View(members = "#code; active; description;")
@View(name = "Standard",
    members = "#code; active; description; displayOrder; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; "
)
@Tab(properties = "displayOrder, code, active, description, tags",
    defaultOrder = "\${displayOrder}")
class PaymentType : IdentifiableWithNotesTagsUserLog() {

    @Column(nullable = false, length = 20, unique = true)
    @Required
    var code: String? = null

    @Column(nullable = false)
    @DefaultValueCalculator(TrueCalculator::class)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    @Column(name = "display_order", nullable = false)
    @DefaultValueCalculator(
        value = IntegerCalculator::class,
        properties = [PropertyValue(name = "value", value = "1")]
    )
    var displayOrder: Int? = null

}