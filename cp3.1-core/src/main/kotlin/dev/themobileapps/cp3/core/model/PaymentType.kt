package dev.themobileapps.cp3.core.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "payment_type")
class PaymentType  : IdentifiableWithNotesMemoTagsUserLog() {

    @Column(nullable = false, length = 20, unique = true)
    var code: String? = null

    @Column(nullable = false)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    @Column(name = "display_order", nullable = false)
    var displayOrder: Int? = null

}