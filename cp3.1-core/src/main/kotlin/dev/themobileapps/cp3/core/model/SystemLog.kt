package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.model.Identifiable
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.LocalDateTime


@Entity
@Table(name = "system_log")
class SystemLog : Identifiable() {

    @Column(name = "logged_at", nullable = false)
    var loggedAt: LocalDateTime? = null

    @Column(name = "logged_by", length = 50, nullable = false)
    var loggedBy: String? = null

    @Column(length = 50, nullable = false)
    var action: String? = null

    @Column(length = 1000, nullable = false)
    var description: String? = null

}