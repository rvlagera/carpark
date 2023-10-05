package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.action.OnChangeEndDayAction
import dev.themobileapps.cp3.action.OnChangeEndTimeAction
import dev.themobileapps.cp3.enums.DayOfWeek
import org.openxava.annotations.*
import org.openxava.calculators.FalseCalculator
import org.openxava.calculators.StringCalculator
import javax.persistence.*

@Entity
@Table(name = "base_rate")
@View(members = "#parkerType; description; atEntry; " +
        "startDay, startTime; endDay, endTime; atOnce; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; " +
        "initialRate { initialRate }; " +
        "subsequentRate { subsequentRate }; ")
@Tab(properties = "parkerType.code, description, atEntry, " +
        "startDay, startTime, endDay, endTime, atOnce",
    defaultOrder = "\${parkerType.code}, \${startDay}, \${startTime}")
class HolidayRate : IdentifiableWithNotesTagsUserLog() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "retail_parker_type_id")
    @NoCreate
    @NoModify
    @Required
    @DescriptionsList(descriptionProperties = "code, description", order = "code")
    var parkerType: RetailParkerType? = null

    var description: String? = null

    @Column(name = "at_entry", nullable = false)
    @DefaultValueCalculator(FalseCalculator::class)
    var atEntry: Boolean? = null

    @Column(name = "start_day", nullable = false)
    @Required
    @Enumerated(EnumType.STRING)
    @DefaultValueCalculator(value = DefaultValueCalculator::class,
        properties = arrayOf(PropertyValue(name = "fieldName", value = "Rate.startDay")))
    var startDay: DayOfWeek? = null

    @Column(name = "start_time", length = 5, nullable = false)
    @Required
    @Stereotype("TIME")
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = arrayOf(PropertyValue(name = "string", value = "00:00")))
    var startTime: String? = null

    @Column(name = "end_day", nullable = false)
    @Required
    @Enumerated(EnumType.STRING)
    @DefaultValueCalculator(value = DefaultValueCalculator::class,
        properties = arrayOf(PropertyValue(name = "fieldName", value = "Rate.endDay")))
    @OnChange(OnChangeEndDayAction::class)
    var endDay: DayOfWeek? = null

    @Column(name = "end_time", length = 5, nullable = false)
    @Required
    @Stereotype("TIME")
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = arrayOf(PropertyValue(name = "string", value = "23:59")))
    @OnChange(OnChangeEndTimeAction::class)
    var endTime: String? = null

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