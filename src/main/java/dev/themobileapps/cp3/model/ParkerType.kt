package dev.themobileapps.cp3.model

import org.openxava.annotations.DefaultValueCalculator
import org.openxava.annotations.Required
import org.openxava.annotations.Stereotype
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import org.openxava.calculators.TrueCalculator
import java.math.BigDecimal
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Table

@Entity
@Table(name = "parker_type")
@View(members = "#code; active; description; ")
@View(name = "Standard", members = "#code; active; description; gracePeriod; lostTicketFee; " +
        "tags; createdBy, dateCreated; updatedBy, dateUpdated; " +
        "notes { notes }; ")
@Tab(properties = "code, active, description, gracePeriod, lostTicketFee, tags",
    defaultOrder = "\${code}")
class ParkerType : IdentifiableWithNotesMemoTagsUserLog() {

    @Column(nullable = false, length = 20, unique = true)
    @Required
    var code: String? = null

    @Column(nullable = false)
    @DefaultValueCalculator(TrueCalculator::class)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    @Column(name = "grace_period", nullable = false)
    var gracePeriod: Int? = null

    @Column(name = "lost_ticket_fee", nullable = false)
    @Stereotype("MONEY")
    var lostTicketFee: BigDecimal? = null
}