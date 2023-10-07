package dev.themobileapps.cp3.model

import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.ListProperties
import org.openxava.annotations.ReadOnly
import org.openxava.annotations.Stereotype
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import java.math.BigDecimal
import java.util.Date
import javax.persistence.*

@Entity
@Table(name = "transaction_day")
@View(members = "#openedAt; openedBy; closedAt; closedBy; ")
@View(name = "Standard", members = "#terminal, transactionDay; " +
        "openedAt, openedBy; closedAt, closedBy; " +
        "begOrNo, endOrNo; begTransNo, endTransNo; " +
        "begGrandSales, endGrandSales; " +
        "grossSales, grossSalesCnt; vatSales, vatSalesCnt; " +
        "vat, vatCnt; vatExempt, vatExemptCnt; " +
        "zeroRated, zeroRatedCnt; " +
        "deductSenior, deductSeniorCnt; deductPwd, deductPwdCnt; " +
        "deductOthers, deductOthersCnt; deductReturns, deductReturnsCnt; " +
        "deductVoids, deductVoidsCnt; " +
        "adjvatDsenior, adjvatDseniorCnt; adjvatDpwd, adjvatDpwdCnt; " +
        "adjvatDothers, adjvatDothersCnt; adjvatReturns, adjvatReturnsCnt; " +
        "adjvatOthers, adjvatOthersCnt; " +
        "vatPayable; netSales; zCounter; " +
        "shifts {shifts}; ")
@Tab(properties = "terminal.code, openedAt, openedBy.username, " +
        "closedAt, closedBy.username",
    defaultOrder = "\${terminal.code}, \${openedAt} DESC")
class TransactionDay : Identifiable() {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id")
    @DescriptionsList(descriptionProperties = "code, description")
    var terminal: Terminal? = null

    @Column(name = "opened_at", nullable = false)
    @Stereotype("DATETIME")
    var openedAt: Date? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opened_by_id")
    @DescriptionsList(descriptionProperties = "username")
    var openedBy: UserAccess? = null

    @Column(name = "closed_ate")
    @Stereotype("DATETIME")
    var closedAt: Date? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "closed_by_id")
    @DescriptionsList(descriptionProperties = "username")
    var closedBy: UserAccess? = null

    @OneToMany(mappedBy = "transactionDay", cascade = arrayOf(CascadeType.ALL))
    @ListProperties("openedAt, openedBy.username, closedAt, closedBy.username")
    @OrderBy("openedAt DESC")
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
    @Stereotype("MONEY")
    var begGrandSales: BigDecimal? = null

    @Column(name = "end_grand_sales", nullable = false)
    @Stereotype("MONEY")
    var endGrandSales: BigDecimal? = null

    @Column(name = "gross_sales", nullable = false)
    @Stereotype("MONEY")
    var grossSales: BigDecimal? = null

    @Column(name = "gross_sales_cnt", nullable = false)
    var grossSalesCnt: Int? = null

    @Column(name = "vat_sales", nullable = false)
    @Stereotype("MONEY")
    var vatSales: BigDecimal? = null

    @Column(name = "vat_sales_cnt", nullable = false)
    var vatSalesCnt: Int? = null

    @Column(nullable = false)
    @Stereotype("MONEY")
    var vat: BigDecimal? = null

    @Column(name = "vat_cnt", nullable = false)
    var vatCnt: Int? = null

    @Column(name = "vat_exempt", nullable = false)
    @Stereotype("MONEY")
    var vatExempt: BigDecimal? = null

    @Column(name = "vat_exempt_cnt", nullable = false)
    var vatExemptCnt: Int? = null

    @Column(name = "zero_rated", nullable = false)
    @Stereotype("MONEY")
    var zeroRated: BigDecimal? = null

    @Column(name = "zero_rated_cnt", nullable = false)
    var zeroRatedCnt: Int? = null

    @Column(name = "deduct_senior", nullable = false)
    @Stereotype("MONEY")
    var deductSenior: BigDecimal? = null

    @Column(name = "deduct_senior_cnt", nullable = false)
    var deductSeniorCnt: Int? = null

    @Column(name = "deduct_pwd", nullable = false)
    @Stereotype("MONEY")
    var deductPwd: BigDecimal? = null

    @Column(name = "deduct_pwd_cnt", nullable = false)
    var deductPwdCnt: Int? = null

    @Column(name = "deduct_others", nullable = false)
    @Stereotype("MONEY")
    var deductOthers: BigDecimal? = null

    @Column(name = "deduct_others_cnt", nullable = false)
    var deductOthersCnt: Int? = null

    @Column(name = "deduct_returns", nullable = false)
    @Stereotype("MONEY")
    var deductReturns: BigDecimal? = null

    @Column(name = "deduct_returns_cnt", nullable = false)
    var deductReturnsCnt: Int? = null

    @Column(name = "deduct_voids", nullable = false)
    @Stereotype("MONEY")
    var deductVoids: BigDecimal? = null

    @Column(name = "deduct_voids_cnt", nullable = false)
    var deductVoidsCnt: Int? = null

    @Column(name = "ajdvat_dsenior", nullable = false)
    @Stereotype("MONEY")
    var adjvatDsenior: BigDecimal? = null

    @Column(name = "adjvat_dsenior_cnt", nullable = false)
    var adjvatDseniorCnt: Int? = null

    @Column(name = "adjvat_dpwd", nullable = false)
    @Stereotype("MONEY")
    var adjvatDpwd: BigDecimal? = null

    @Column(name = "adjvat_dpwd_cnt", nullable = false)
    var adjvatDpwdCnt: Int? = null

    @Column(name = "adjvat_dothers", nullable = false)
    @Stereotype("MONEY")
    var adjvatDothers: BigDecimal? = null

    @Column(name = "adjvat_dothers_cnt", nullable = false)
    var adjvatDothersCnt: Int? = null

    @Column(name = "adjvat_returns", nullable = false)
    @Stereotype("MONEY")
    var adjvatReturns: BigDecimal? = null

    @Column(name = "adjvat_returns_cnt", nullable = false)
    var adjvatReturnsCnt: Int? = null

    @Column(name = "adjvat_others", nullable = false)
    @Stereotype("MONEY")
    var adjvatOthers: BigDecimal? = null

    @Column(name = "adjvat_others_cnt", nullable = false)
    var adjvatOthersCnt: Int? = null

    @Column(name = "vat_payable", nullable = false)
    @Stereotype("MONEY")
    var vatPayable: BigDecimal? = null

    @Column(name = "net_sales", nullable = false)
    @Stereotype("MONEY")
    var netSales: BigDecimal? = null

    @Column(name = "z_counter", nullable = false)
    private var zCounter: Int? = null

}