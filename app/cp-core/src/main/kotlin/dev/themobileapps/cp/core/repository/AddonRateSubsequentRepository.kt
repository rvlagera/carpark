package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.AddonRate
import dev.themobileapps.cp.core.model.AddonRateSubsequent
import org.springframework.data.jpa.repository.JpaRepository

interface AddonRateSubsequentRepository : JpaRepository<AddonRateSubsequent, Int> {

    fun findAllByAddonRateOrderByStartsAt(addonRate: AddonRate): List<AddonRateSubsequent>

}