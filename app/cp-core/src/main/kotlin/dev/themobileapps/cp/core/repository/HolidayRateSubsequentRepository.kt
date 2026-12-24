package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.HolidayRate
import dev.themobileapps.cp.core.model.HolidayRateSubsequent
import org.springframework.data.jpa.repository.JpaRepository

interface HolidayRateSubsequentRepository : JpaRepository<HolidayRateSubsequent, Int> {
    fun findAllByHolidayRateOrderByStartsAt(holidayRate: HolidayRate) : List<HolidayRateSubsequent>
}