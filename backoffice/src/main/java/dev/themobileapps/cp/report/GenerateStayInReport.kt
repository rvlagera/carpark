package dev.themobileapps.cp.report

import dev.themobileapps.cp.model.ParkerType
import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.NoCreate
import org.openxava.annotations.NoModify
import java.util.*
import javax.persistence.FetchType
import javax.persistence.ManyToOne

class GenerateStayInReport {

    var cutoffDate: Date? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @DescriptionsList(descriptionProperties = "code, description")
    @NoCreate
    @NoModify
    var parkerType: ParkerType? = null

}