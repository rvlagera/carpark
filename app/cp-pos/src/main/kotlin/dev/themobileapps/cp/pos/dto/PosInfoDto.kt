package dev.themobileapps.cp.pos.dto

import dev.themobileapps.cp.core.model.RetailTransaction

data class PosInfoDto(
    var processed: Boolean = false,
    var transaction: RetailTransaction? = null,
    var updateStatusIfCanceled: Boolean = false
)