package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.BaseRate
import dev.themobileapps.cp.core.model.BaseRateInitial
import org.springframework.data.jpa.repository.JpaRepository

interface BaseRateInitialRepository : JpaRepository<BaseRateInitial, Int> {

    fun findAllByBaseRateOrderByStartsAt(baseRate: BaseRate): List<BaseRateInitial>

}