package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.AddonRate
import dev.themobileapps.cp.core.model.ParkerType
import org.springframework.data.jpa.repository.JpaRepository

interface AddonRateRepository : JpaRepository<AddonRate, Int> {

    fun existsByParkerType(parkerType: ParkerType): Boolean

    fun findAllByParkerTypeAndAtEntryOrderByStartDayAscStartTimeAsc(
        parkerType: ParkerType,
        atEntry: Boolean
    ) : List<AddonRate>

}
