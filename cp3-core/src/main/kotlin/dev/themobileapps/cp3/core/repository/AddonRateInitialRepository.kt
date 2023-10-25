package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.AddonRate
import dev.themobileapps.cp3.core.model.AddonRateInitial
import org.springframework.data.jpa.repository.JpaRepository

interface AddonRateInitialRepository : JpaRepository<AddonRateInitial, Int> {

    fun findAllByAddonRateOrderByStartsAt(addonRate: AddonRate): List<AddonRateInitial>

}