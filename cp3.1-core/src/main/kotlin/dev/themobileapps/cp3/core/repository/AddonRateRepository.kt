package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.AddonRate
import dev.themobileapps.cp3.core.model.ParkerType
import org.springframework.data.jpa.repository.JpaRepository

interface AddonRateRepository : JpaRepository<AddonRate, Int> {

    fun existsByParkerType(parkerType: ParkerType): Boolean

    fun findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(
        parkerType: ParkerType,
        atEntry: Boolean
    ) : List<AddonRate>

}
