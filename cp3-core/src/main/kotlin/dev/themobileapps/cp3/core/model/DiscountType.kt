package dev.themobileapps.cp3.core.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.math.BigDecimal


@Entity
@Table(name = "discount_type")
class DiscountType : IdentifiableWithNotesMemoTagsUserLog() {

    @Column(nullable = false, length = 20, unique = true)
    var code: String? = null

    @Column(nullable = false)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    @Column(name = "discount_percent", nullable = false)
    var discountPercent: BigDecimal? = null

    @Column(name = "without_vat", nullable = false)
    var withoutVat: Boolean? = null

}