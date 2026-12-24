package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.BaseRate
import dev.themobileapps.cp.core.model.BaseRateSubsequent
import org.springframework.data.jpa.repository.JpaRepository

interface BaseRateSubsequentRepository : JpaRepository<BaseRateSubsequent, Int> {

    fun findAllByBaseRateOrderByStartsAt(baseRate: BaseRate): List<BaseRateSubsequent>

}