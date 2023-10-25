package dev.themobileapps.cp3.core.model

import jakarta.persistence.*
import java.time.LocalDateTime

@MappedSuperclass
open class IdentifiableWithNotesMemoTagsUserLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @Column(columnDefinition = "text")
    var notes: String? = null

    var tags: String? = null

    @Column(name = "created_by")
    var createdBy: String? = null

    @Column(name = "date_created")
    var dateCreated: LocalDateTime? = null

    @Column(name = "updated_by")
    var updatedBy: String? = null

    @Column(name = "date_updated")
    var dateUpdated: LocalDateTime? = null

}