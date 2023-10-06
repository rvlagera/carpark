package dev.themobileapps.cp3.model

import org.openxava.annotations.DescriptionsList
import javax.persistence.*

@Entity
@Table(name = "transaction_shift")
class TransactionShift : Identifiable() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id")
    @DescriptionsList(descriptionProperties = "code, description")
    var terminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_day_id")
    var transactionDay: TransactionDay? = null
}