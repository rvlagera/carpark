package dev.themobileapps.cp3.core.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "holiday_rate",
    indexes = arrayOf(Index(columnList = "parker_type_id, start_date",
        unique = true)))
class HolidayRate : IdentifiableWithNotesTagsUserLog() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parker_type_id")
    var parkerType: ParkerType? = null

    var description: String? = null

    @Column(name = "at_entry", nullable = false)
    var atEntry: Boolean? = null

    @Column(name = "start_date", nullable = false)
    var startDate: LocalDateTime? = null

    @Column(name = "end_date", nullable = false)
    var endDate: LocalDateTime? = null

    @Column(name = "at_once", nullable = false)
    var atOnce: Boolean? = null

    @OneToMany(mappedBy = "holidayRate", cascade = arrayOf(CascadeType.ALL))
    var initialRate: List<HolidayRateInitial>? = null

    @OneToMany(mappedBy = "holidayRate", cascade = arrayOf(CascadeType.ALL))
    var subsequentRate: List<HolidayRateSubsequent>? = null

}