package dev.themobileapps.cp.pos.dto

import java.time.LocalDate

data class PrintEJournalDto(
    var proceed: Boolean = false,
    var transactionDay: LocalDate = LocalDate.now()
)