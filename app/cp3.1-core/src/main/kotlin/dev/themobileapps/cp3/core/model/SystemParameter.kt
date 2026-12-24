package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.model.IdentifiableWithNotesTagsUserLog
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Index
import jakarta.persistence.Table


@Entity
@Table(name = "system_parameter",
    indexes = arrayOf(Index(columnList = "key, applies_to", unique = true)))
class SystemParameter : IdentifiableWithNotesTagsUserLog() {

    @Column(length = 100, nullable = false)
    var key: String? = null

    @Column(name = "applies_to", length = 50, nullable = false)
    var appliesTo: String? = null

    @Column(nullable = false, columnDefinition = "text")
    var value: String? = null

    var description: String? = null

}