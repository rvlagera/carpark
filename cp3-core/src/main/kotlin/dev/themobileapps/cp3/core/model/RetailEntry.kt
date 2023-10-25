package dev.themobileapps.cp3.core.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "retail_entry")
class RetailEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id")
    var terminal: Terminal? = null

    @Column(name = "time_of_entry", nullable = false)
    var timeOfEntry: LocalDateTime? = null

    @Column(name = "card_uid", length = 20, nullable = false)
    var cardUid: String? = null

    @Column(name = "plate_no", length = 20)
    var plateNo: String? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_access_id")
    var user: UserAccess? = null

}