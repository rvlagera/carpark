package dev.themobileapps.cp3.pos.dto

import dev.themobileapps.cp3.core.model.RetailTransaction

data class PosInfoDto(
    var processed: Boolean = false,
    var transaction: RetailTransaction? = null,
    var updateStatusIfCanceled: Boolean = false
)