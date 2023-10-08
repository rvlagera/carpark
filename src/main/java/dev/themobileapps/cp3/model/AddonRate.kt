package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.action.OnChangeEndDayAction
import dev.themobileapps.cp3.action.OnChangeEndTimeAction
import dev.themobileapps.cp3.calculator.DefaultFieldValueCalculator
import dev.themobileapps.cp3.enums.DayOfWeek
import org.openxava.annotations.*
import org.openxava.calculators.FalseCalculator
import org.openxava.calculators.StringCalculator
import javax.persistence.*

@Entity
@Table(name = "addon_rate",
    indexes = arrayOf(Index(columnList = "parker_type_id, start_day, start_time",
        unique = true)))
@View(members = "#parkerType; description; atEntry; " +
        "startDay, startTime; endDay, endTime; atOnce; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; " +
        "initialRate { initialRate }; " +
        "subsequentRate { subsequentRate }; ")
@Tab(properties = "parkerType.code, description, atEntry, " +
        "startDay, startTime, endDay, endTime, atOnce",
    defaultOrder = "\${parkerType.code}, \${startDay}, \${startTime}")
class AddonRate : IdentifiableWithNotesTagsUserLog() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parker_type_id")
    @NoCreate @NoModify
    @DescriptionsList(descriptionProperties = "code, description", order = "code")
    @Required
    var parkerType: ParkerType? = null

    var description: String? = null

    @Column(name = "at_entry", nullable = false)
    @DefaultValueCalculator(FalseCalculator::class)
    var atEntry: Boolean? = null

    @Column(name = "start_day", nullable = false)
    @Enumerated(EnumType.STRING)
    @DefaultValueCalculator(value = DefaultFieldValueCalculator::class,
        properties = arrayOf(PropertyValue(name = "fieldName", value = "Rate.startDay")))
    @Required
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
    @DefaultValueCalculator(value = DefaultFieldValueCalculator::class,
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

    @OneToMany(mappedBy = "addonRate", cascade = arrayOf(CascadeType.ALL))
    @ListProperties("startsAt, amount, interval, endsAt, rateCode, minimumParked")
    @OrderBy("startsAt")
    var initialRate: List<AddonRateInitial>? = null

    @OneToMany(mappedBy = "addonRate", cascade = arrayOf(CascadeType.ALL))
    @ListProperties("startsAt, amount, interval, endsAt, rateCode, minimumParked")
    @OrderBy("startsAt")
    var subsequentRate: List<AddonRateSubsequent>? = null

}