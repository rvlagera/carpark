package dev.themobileapps.cp3.model

import org.openxava.annotations.Hidden
import javax.persistence.*

@MappedSuperclass
class Identifiable {

    @Id
    @Hidden
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

}