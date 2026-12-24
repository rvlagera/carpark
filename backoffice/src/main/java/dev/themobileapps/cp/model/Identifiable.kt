package dev.themobileapps.cp.model

import org.openxava.annotations.Hidden
import javax.persistence.*

@MappedSuperclass
open class Identifiable {

    @Id
    @Hidden
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

}