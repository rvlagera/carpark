package dev.themobileapps.cp3.core.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "retail_snapshot")
class RetailSnapshot : Identifiable() {

    @Column(name = "entry_image1")
    var entryImage1: ByteArray? = null

    @Column(name = "entry_image2")
    var entryImage2: ByteArray? = null

    @Column(name = "exit_image1")
    var exitImage1: ByteArray? = null

    @Column(name = "exit_image2")
    var exitImage2: ByteArray? = null

}