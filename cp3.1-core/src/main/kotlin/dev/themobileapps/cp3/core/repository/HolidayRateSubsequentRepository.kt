package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.HolidayRate
import dev.themobileapps.cp3.core.model.HolidayRateSubsequent
import org.springframework.data.jpa.repository.JpaRepository

interface HolidayRateSubsequentRepository : JpaRepository<HolidayRateSubsequent, Int> {
    fun findAllByHolidayRateOrderByStartsAt(holidayRate: HolidayRate) : List<HolidayRateSubsequent>
}