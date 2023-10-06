package dev.themobileapps.cp3.model

import org.openxava.annotations.Tab
import javax.persistence.Entity
import javax.persistence.Table

@Entity
@Table(name = "transaction_day")
class TransactionDay : Identifiable() {
}