package dev.themobileapps.cp3.model

import org.openxava.annotations.DefaultValueCalculator
import org.openxava.annotations.Required
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import org.openxava.calculators.TrueCalculator
import org.openxava.calculators.ZeroBigDecimalCalculator
import java.math.BigDecimal
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Table

@Entity
@Table(name = "discount_type")
@View(members = "#code; active; description; " +
        "discountPercent; withoutVat; ")
@View(name = "Standard", members = "#code; active; description; " +
        "discountPercent; withoutVat; " +
        "tags; createdBy, dateCreated; updatedBy, dateUpdated; " +
        "notes { notes }; ")
@Tab(properties = "code, active, description, discountPercent, withoutVat, tags",
    defaultOrder = "\${code}")
class DiscountType : IdentifiableWithNotesMemoTagsUserLog() {

    @Column(nullable = false, length = 20, unique = true)
    @Required
    var code: String? = null

    @Column(nullable = false)
    @DefaultValueCalculator(TrueCalculator::class)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    @Column(name = "discount_percent", nullable = false)
    @DefaultValueCalculator(ZeroBigDecimalCalculator::class)
    var discountPercent: BigDecimal? = null

    @Column(name = "without_vat", nullable = false)
    @DefaultValueCalculator(TrueCalculator::class)
    var withoutVat: Boolean? = null

}