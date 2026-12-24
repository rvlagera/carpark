package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.BaseRateInitial
import org.springframework.data.jpa.repository.JpaRepository

interface BaseRateInitialRepository : JpaRepository<BaseRateInitial, Int> {

    fun findAllByBaseRateOrderByStartsAt(baseRate: BaseRate): List<BaseRateInitial>

}