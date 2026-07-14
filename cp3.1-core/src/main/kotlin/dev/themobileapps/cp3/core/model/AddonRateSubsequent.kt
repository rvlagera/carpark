package dev.themobileapps.cp3.core.model

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "addon_rate_subsequent")
class AddonRateSubsequent : Identifiable() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "addon_rate_id")
    var addonRate: AddonRate? = null

    @Column(name = "starts_at", nullable = false)
    var startsAt: Int? = null

    @Column(nullable = false)
    var amount: BigDecimal? = null

    @Column(nullable = false)
    var interval: Int? = null

    @Column(name = "ends_at", nullable = false)
    var endsAt: Int? = null

    @Column(name = "rate_code", length = 2, nullable = false)
    var rateCode: String? = null

    @Column(name = "minimum_parked", nullable = false)
    var minimumParked: Int? = null

}