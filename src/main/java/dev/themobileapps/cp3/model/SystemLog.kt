package dev.themobileapps.cp3.model

import org.openxava.annotations.Required
import org.openxava.annotations.Stereotype
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import java.util.Date
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Table

@Entity
@Table(name = "system_log")
@View(members = "#loggedAt; loggedBy; action; description; ")
@Tab(properties = "loggedAt, loggedBy, action, description",
    defaultOrder = "\${loggedAt} desc")
class SystemLog : Identifiable() {

    @Column(name = "logged_at", nullable = false)
    @Stereotype("DATETIME")
    @Required
    var loggedAt: Date? = null

    @Column(name = "logged_by", length = 50, nullable = false)
    @Required
    var loggedBy: String? = null

    @Column(length = 50, nullable = false)
    @Required
    var action: String? = null

    @Column(length = 1000, nullable = false)
    @Required
    @Stereotype("MEMO")
    var description: String? = null

}