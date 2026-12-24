package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.BaseRate
import dev.themobileapps.cp.core.model.ParkerType
import org.springframework.data.jpa.repository.JpaRepository

interface BaseRateRepository : JpaRepository<BaseRate, Int> {

    fun findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(
        parkerType: ParkerType,
        atEntry: Boolean
    ) : List<BaseRate>

}