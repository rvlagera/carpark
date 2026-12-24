package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.AddonRate
import dev.themobileapps.cp.core.model.AddonRateInitial
import org.springframework.data.jpa.repository.JpaRepository

interface AddonRateInitialRepository : JpaRepository<AddonRateInitial, Int> {

    fun findAllByAddonRateOrderByStartsAt(addonRate: AddonRate): List<AddonRateInitial>

}