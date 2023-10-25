package dev.themobileapps.cp3.core.model

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "holiday_rate_subsequent")
class HolidayRateSubsequent : Identifiable() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "holiday_rate_id")
    var holidayRate: HolidayRate? = null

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