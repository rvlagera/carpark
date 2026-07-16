package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.HolidayRate
import dev.themobileapps.cp3.core.model.ParkerType
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDateTime

interface HolidayRateRepository : JpaRepository<HolidayRate, Int> {

    fun findAllByParkerTypeAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndAtEntryOrderByStartDate(
        parkerType: ParkerType,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        atEntry: Boolean
    ) : List<HolidayRate>

    fun findAllByParkerTypeOrderByStartDate(parkerType: ParkerType): List<HolidayRate>

}
