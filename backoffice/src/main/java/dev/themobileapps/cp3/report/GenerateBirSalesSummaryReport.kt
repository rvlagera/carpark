package dev.themobileapps.cp3.report

import dev.themobileapps.cp3.model.Terminal
import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.NoCreate
import org.openxava.annotations.NoModify
import java.util.Date
import javax.persistence.FetchType
import javax.persistence.ManyToOne

class GenerateBirSalesSummaryReport {

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @DescriptionsList(descriptionProperties = "code, description")
    @NoCreate
    @NoModify
    var terminal: Terminal? = null

    var startDate: Date? = null

    var endDate: Date? = null

}