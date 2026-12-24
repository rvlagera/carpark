package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.HolidayRate
import dev.themobileapps.cp.core.model.HolidayRateInitial
import org.springframework.data.jpa.repository.JpaRepository

interface HolidayRateInitialRepository : JpaRepository<HolidayRateInitial, Int> {
    fun findAllByHolidayRateOrderByStartsAt(holidayRate: HolidayRate) : List<HolidayRateInitial>
}