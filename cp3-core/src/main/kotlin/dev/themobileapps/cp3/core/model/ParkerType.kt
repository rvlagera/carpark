package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.model.IdentifiableWithNotesMemoTagsUserLog
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "parker_type")
class ParkerType : IdentifiableWithNotesMemoTagsUserLog() {

    @Column(nullable = false, length = 20, unique = true)
    var code: String? = null

    @Column(nullable = false)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    @Column(name = "grace_period", nullable = false)
    var gracePeriod: Int? = null
}