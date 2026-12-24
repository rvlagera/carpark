package dev.themobileapps.cp3.model

import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.ReadOnly
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import java.util.Date
import javax.persistence.*

@Entity
@Table(name = "retail_entry")
@View(members = "#id; timeOfEntry; cardUid; plateNo; user; ")
@Tab(properties = "timeOfEntry, cardUid, plateNo, user.username",
    defaultOrder = "\${timeOfEntry} desc")
class RetailEntry {

    @Id
    @ReadOnly
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id")
    @DescriptionsList(descriptionProperties = "code, description")
    @ReadOnly
    var terminal: Terminal? = null

    @Column(name = "time_of_entry", nullable = false)
    @ReadOnly
    var timeOfEntry: Date? = null

    @Column(name = "card_uid", length = 20, nullable = false)
    @ReadOnly
    var cardUid: String? = null

    @Column(name = "plate_no", length = 20)
    @ReadOnly
    var plateNo: String? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_access_id")
    @ReadOnly
    @DescriptionsList(descriptionProperties = "code, firstName, lastName")
    var user: UserAccess? = null

}