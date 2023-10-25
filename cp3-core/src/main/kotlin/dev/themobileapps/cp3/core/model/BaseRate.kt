package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.enums.DayOfWeek
import jakarta.persistence.*


@Entity
@Table(name = "base_rate",
    indexes = arrayOf(Index(columnList = "parker_type_id, start_day, start_time",
        unique = true)))
class BaseRate : IdentifiableWithNotesTagsUserLog() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parker_type_id")
    var parkerType: ParkerType? = null

    var description: String? = null

    @Column(name = "at_entry", nullable = false)
    var atEntry: Boolean? = null

    @Column(name = "start_day", nullable = false)
    @Enumerated(EnumType.STRING)
    var startDay: DayOfWeek? = null

    @Column(name = "start_time", length = 5, nullable = false)
    var startTime: String? = null

    @Column(name = "end_day", nullable = false)
    @Enumerated(EnumType.STRING)
    var endDay: DayOfWeek? = null

    @Column(name = "end_time", length = 5, nullable = false)
    var endTime: String? = null

    @Column(name = "at_once", nullable = false)
    var atOnce: Boolean? = null

    @OneToMany(mappedBy = "baseRate", cascade = arrayOf(CascadeType.ALL))
    var initialRate: List<BaseRateInitial>? = null

    @OneToMany(mappedBy = "baseRate", cascade = arrayOf(CascadeType.ALL))
    var subsequentRate: List<BaseRateSubsequent>? = null

}