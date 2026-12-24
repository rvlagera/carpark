package dev.themobileapps.cp3.report

import dev.themobileapps.cp3.model.ParkerType
import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.NoCreate
import org.openxava.annotations.NoModify
import java.util.*
import javax.persistence.FetchType
import javax.persistence.ManyToOne

class GenerateZeroAmountTransactionReport {

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @DescriptionsList(descriptionProperties = "code, description")
    @NoCreate
    @NoModify
    var parkerType: ParkerType? = null

    var startDate: Date? = null

    var endDate: Date? = null

}