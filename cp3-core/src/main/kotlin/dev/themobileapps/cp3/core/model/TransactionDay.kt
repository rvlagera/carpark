package dev.themobileapps.cp3.core.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "transaction_day")
class TransactionDay : Identifiable() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id")
    var terminal: Terminal? = null

    @Column(name = "opened_at", nullable = false)
    var openedAt: LocalDateTime? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opened_by_id")
    var openedBy: UserAccess? = null

    @Column(name = "closed_ate")
    var closedAt: LocalDateTime? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "closed_by_id")
    var closedBy: UserAccess? = null

    @OneToMany(mappedBy = "transactionDay", cascade = arrayOf(CascadeType.ALL))
    var shifts: List<TransactionShift>? = null

    @Column(name = "beg_or_no", nullable = false)
    var begOrNo: Int? = null

    @Column(name = "end_or_no", nullable = false)
    var endOrNo: Int? = null

    @Column(name = "beg_trans_no", nullable = false)
    var begTransNo: Int? = null

    @Column(name = "end_trans_no", nullable = false)
    var endTransNo: Int? = null

    @Column(name = "beg_grand_sales", nullable = false)
    var begGrandSales: BigDecimal? = null

    @Column(name = "end_grand_sales", nullable = false)
    var endGrandSales: BigDecimal? = null

    @Column(name = "gross_sales", nullable = false)
    var grossSales: BigDecimal? = null

    @Column(name = "gross_sales_cnt", nullable = false)
    var grossSalesCnt: Int? = null

    @Column(name = "vat_sales", nullable = false)
    var vatSales: BigDecimal? = null

    @Column(name = "vat_sales_cnt", nullable = false)
    var vatSalesCnt: Int? = null

    @Column(nullable = false)
    var vat: BigDecimal? = null

    @Column(name = "vat_cnt", nullable = false)
    var vatCnt: Int? = null

    @Column(name = "vat_exempt", nullable = false)
    var vatExempt: BigDecimal? = null

    @Column(name = "vat_exempt_cnt", nullable = false)
    var vatExemptCnt: Int? = null

    @Column(name = "zero_rated", nullable = false)
    var zeroRated: BigDecimal? = null

    @Column(name = "zero_rated_cnt", nullable = false)
    var zeroRatedCnt: Int? = null

    @Column(name = "deduct_senior", nullable = false)
    var deductSenior: BigDecimal? = null

    @Column(name = "deduct_senior_cnt", nullable = false)
    var deductSeniorCnt: Int? = null

    @Column(name = "deduct_pwd", nullable = false)
    var deductPwd: BigDecimal? = null

    @Column(name = "deduct_pwd_cnt", nullable = false)
    var deductPwdCnt: Int? = null

    @Column(name = "deduct_others", nullable = false)
    var deductOthers: BigDecimal? = null

    @Column(name = "deduct_others_cnt", nullable = false)
    var deductOthersCnt: Int? = null

    @Column(name = "deduct_returns", nullable = false)
    var deductReturns: BigDecimal? = null

    @Column(name = "deduct_returns_cnt", nullable = false)
    var deductReturnsCnt: Int? = null

    @Column(name = "deduct_voids", nullable = false)
    var deductVoids: BigDecimal? = null

    @Column(name = "deduct_voids_cnt", nullable = false)
    var deductVoidsCnt: Int? = null

    @Column(name = "ajdvat_dsenior", nullable = false)
    var adjvatDsenior: BigDecimal? = null

    @Column(name = "adjvat_dsenior_cnt", nullable = false)
    var adjvatDseniorCnt: Int? = null

    @Column(name = "adjvat_dpwd", nullable = false)
    var adjvatDpwd: BigDecimal? = null

    @Column(name = "adjvat_dpwd_cnt", nullable = false)
    var adjvatDpwdCnt: Int? = null

    @Column(name = "adjvat_dothers", nullable = false)
    var adjvatDothers: BigDecimal? = null

    @Column(name = "adjvat_dothers_cnt", nullable = false)
    var adjvatDothersCnt: Int? = null

    @Column(name = "adjvat_returns", nullable = false)
    var adjvatReturns: BigDecimal? = null

    @Column(name = "adjvat_returns_cnt", nullable = false)
    var adjvatReturnsCnt: Int? = null

    @Column(name = "adjvat_others", nullable = false)
    var adjvatOthers: BigDecimal? = null

    @Column(name = "adjvat_others_cnt", nullable = false)
    var adjvatOthersCnt: Int? = null

    @Column(name = "vat_payable", nullable = false)
    var vatPayable: BigDecimal? = null

    @Column(name = "net_sales", nullable = false)
    var netSales: BigDecimal? = null

    @Column(name = "z_counter", nullable = false)
    var zcounter: Int? = null

}