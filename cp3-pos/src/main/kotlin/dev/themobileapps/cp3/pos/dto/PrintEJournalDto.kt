package dev.themobileapps.cp3.pos.dto

import java.time.LocalDate

data class PrintEJournalDto(
    var proceed: Boolean = false,
    var transactionDay: LocalDate = LocalDate.now()
)