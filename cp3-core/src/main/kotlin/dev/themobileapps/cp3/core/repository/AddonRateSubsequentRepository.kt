package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.AddonRate
import dev.themobileapps.cp3.core.model.AddonRateSubsequent
import org.springframework.data.jpa.repository.JpaRepository

interface AddonRateSubsequentRepository : JpaRepository<AddonRateSubsequent, Int> {

    fun findAllByAddonRateOrderByStartsAt(addonRate: AddonRate): List<AddonRateSubsequent>

}