package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.action.OnChangeRateCodeToUpperCase
import org.openxava.annotations.DefaultValueCalculator
import org.openxava.annotations.OnChange
import org.openxava.annotations.PropertyValue
import org.openxava.annotations.Stereotype
import org.openxava.annotations.View
import org.openxava.calculators.IntegerCalculator
import org.openxava.calculators.StringCalculator
import org.openxava.calculators.ZeroBigDecimalCalculator
import org.openxava.calculators.ZeroIntegerCalculator
import java.math.BigDecimal
import javax.persistence.*

@Entity
@Table(name = "base_rate_initial")
@View(members = "#startsAt; amount; interval; endsAt; rateCode; minimumParked;")
class BaseRateInitial : Identifiable() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "base_rate_id")
    var baseRate: BaseRate? = null

    @Column(name = "starts_at", nullable = false)
    @DefaultValueCalculator(value = IntegerCalculator::class,
        properties = arrayOf(PropertyValue(name = "value", value = "1")))
    var startsAt: Int? = null

    @Column(nullable = false)
    @DefaultValueCalculator(ZeroBigDecimalCalculator::class)
    @Stereotype("MONEY")
    var amount: BigDecimal? = null

    @Column(nullable = false)
    @DefaultValueCalculator(value = IntegerCalculator::class,
        properties = arrayOf(PropertyValue(name = "value", value = "60")))
    var interval: Int? = null

    @Column(name = "ends_at", nullable = false)
    @DefaultValueCalculator(ZeroIntegerCalculator::class)
    var endsAt: Int? = null

    @Column(name = "rate_code", length = 2, nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = arrayOf(PropertyValue(name = "string", value = "")))
    @OnChange(OnChangeRateCodeToUpperCase::class)
    var rateCode: String? = null

    @Column(name = "minimum_parked", nullable = false)
    @DefaultValueCalculator(ZeroIntegerCalculator::class)
    var minimumParked: Int? = null

}