package dev.themobileapps.cp3.model

import org.openxava.annotations.View
import javax.persistence.Entity
import javax.persistence.Table

@Entity
@Table(name = "addon_rate")
@View(members = """#parkerType; description; atEntry; 
    |startDay, startTime; endDay, endTime; atOnce; 
    |notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; 
    |initialRate { initialRate }; 
    |subsequentRate { subsequentRate };
    |"""
)
class AddonRate : IdentifiableWithNotesTagsUserLog() {


}