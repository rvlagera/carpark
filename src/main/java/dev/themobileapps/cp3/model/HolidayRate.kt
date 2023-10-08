package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.action.OnChangeEndDayAction
import dev.themobileapps.cp3.action.OnChangeEndTimeAction
import dev.themobileapps.cp3.enums.DayOfWeek
import org.openxava.annotations.*
import org.openxava.calculators.FalseCalculator
import org.openxava.calculators.StringCalculator
import java.util.Date
import javax.persistence.*

@Entity
@Table(name = "holiday_rate",
    indexes = arrayOf(Index(columnList = "parker_type_id, start_date",
        unique = true)))
@View(members = "#parkerType; description; atEntry; " +
        "startDate; endDate; atOnce; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; " +
        "initialRate { initialRate }; " +
        "subsequentRate { subsequentRate }; ")
@Tab(properties = "parkerType.code, description, atEntry, " +
        "startDay, startTime, endDay, endTime, atOnce",
    defaultOrder = "\${parkerType.code}, \${startDate}")
class HolidayRate : IdentifiableWithNotesTagsUserLog() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parker_type_id")
    @NoCreate
    @NoModify
    @Required
    @DescriptionsList(descriptionProperties = "code, description", order = "code")
    var parkerType: ParkerType? = null

    var description: String? = null

    @Column(name = "at_entry", nullable = false)
    @DefaultValueCalculator(FalseCalculator::class)
    var atEntry: Boolean? = null

    @Column(name = "start_date", nullable = false)
    @Stereotype("DATETIME")
    @Required
    var startDate:Date? = null

    @Column(name = "end_date", nullable = false)
    @Stereotype("DATETIME")
    @Required
    @OnChange(OnChangeEndDayAction::class)
    var endDate: Date? = null

    @Column(name = "at_once", nullable = false)
    @DefaultValueCalculator(FalseCalculator::class)
    var atOnce: Boolean? = null

    @OneToMany(mappedBy = "holidayRate", cascade = arrayOf(CascadeType.ALL))
    @ListProperties("startsAt, amount, interval, endsAt, rateCode, minimumParked")
    @OrderBy("startsAt")
    var initialRate: List<HolidayRateInitial>? = null

    @OneToMany(mappedBy = "holidayRate", cascade = arrayOf(CascadeType.ALL))
    @ListProperties("startsAt, amount, interval, endsAt, rateCode, minimumParked")
    @OrderBy("startsAt")
    var subsequentRate: List<HolidayRateSubsequent>? = null

}