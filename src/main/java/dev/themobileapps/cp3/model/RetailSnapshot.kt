package dev.themobileapps.cp3.model

import org.openxava.annotations.Stereotype
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.OneToOne
import javax.persistence.Table

@Entity
@Table(name = "retail_snapshot")
@View(members = "Entry [entryImage1, entryImage2;];, Exit [exitImage1, exitImage2;]; ")
class RetailSnapshot : Identifiable() {

    @Column(name = "entry_image1")
    @Stereotype("PHOTO")
    val entryImage1: ByteArray? = null

    @Column(name = "entry_image2")
    @Stereotype("PHOTO")
    val entryImage2: ByteArray? = null

    @Column(name = "exit_image1")
    @Stereotype("PHOTO")
    val exitImage1: ByteArray? = null

    @Column(name = "exit_image2")
    @Stereotype("PHOTO")
    val exitImage2: ByteArray? = null
}