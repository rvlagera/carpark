package dev.themobileapps.cp.report

import dev.themobileapps.cp.model.Terminal
import dev.themobileapps.cp.model.TransactionDay
import dev.themobileapps.cp.model.TransactionShift
import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.NoCreate
import org.openxava.annotations.NoModify
import org.openxava.annotations.ReferenceView
import javax.persistence.FetchType
import javax.persistence.ManyToOne

class GenerateTransactionShiftReport {

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(descriptionProperties = "code, description")
    @NoCreate
    @NoModify
    var terminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(
        descriptionProperties = "openedAt, closedAt",
        depends = "terminal",
        condition = "\${terminal.id} = ?",
        order = "\${openedAt} DESC"
    )
    @NoCreate
    @NoModify
    var transactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(
        descriptionProperties = "openedAt, closedAt",
        depends = "transactionDay",
        condition = "\${transactionDay.id} = ?",
        order = "\${openedAt} DESC",
        showReferenceView = true
    )
    @ReferenceView("Search")
    @NoCreate
    @NoModify
    var transactionShift: TransactionShift? = null

}