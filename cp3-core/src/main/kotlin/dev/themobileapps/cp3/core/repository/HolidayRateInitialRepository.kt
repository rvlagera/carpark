package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.HolidayRate
import dev.themobileapps.cp3.core.model.HolidayRateInitial
import org.springframework.data.jpa.repository.JpaRepository

interface HolidayRateInitialRepository : JpaRepository<HolidayRateInitial, Int> {
    fun findAllByHolidayRateOrderByStartsAt(holidayRate: HolidayRate) : List<HolidayRateInitial>
}