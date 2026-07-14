package dev.themobileapps.cp3.report

import dev.themobileapps.cp3.model.Terminal
import dev.themobileapps.cp3.model.TransactionDay
import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.NoCreate
import org.openxava.annotations.NoModify
import javax.persistence.FetchType
import javax.persistence.ManyToOne

class GenerateTransactionDayReport {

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

}