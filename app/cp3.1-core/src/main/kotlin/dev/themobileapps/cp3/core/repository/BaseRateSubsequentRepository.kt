package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.BaseRate
import dev.themobileapps.cp3.core.model.BaseRateSubsequent
import org.springframework.data.jpa.repository.JpaRepository

interface BaseRateSubsequentRepository : JpaRepository<BaseRateSubsequent, Int> {

    fun findAllByBaseRateOrderByStartsAt(baseRate: BaseRate): List<BaseRateSubsequent>

}