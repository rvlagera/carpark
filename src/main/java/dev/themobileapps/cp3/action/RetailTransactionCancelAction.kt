package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.enums.RetailTransactionStatus
import dev.themobileapps.cp3.model.RetailTransaction
import dev.themobileapps.cp3.utility.Common
import org.openxava.actions.ViewBaseAction
import org.openxava.jpa.XPersistence
import java.lang.RuntimeException
import java.util.Date
import javax.persistence.EntityTransaction

class RetailTransactionCancelAction : ViewBaseAction() {
    override fun execute() {
        val transactionId = view.getValueInt("id")
        if (transactionId == 0) {
            addError("save_before_posting")
            return
        }

        val em = XPersistence.createManager()
        val transaction = em.find(RetailTransaction::class.java, transactionId)
        if (transaction != null) {
            if (transaction.status == RetailTransactionStatus.Parked) {
                transaction.status = RetailTransactionStatus.Canceled
                var notes = transaction.notes ?: ""
                notes = notes + (if (notes.isBlank()) "" else "; ") +
                        "Manually canceled by ${Common.getCurrentUser()} at " +
                        "${Common.dateToString(Date(), "MM/dd/yyyy hh:mm a")}"
                transaction.notes = notes
                val emt = XPersistence.createManager()
                var tx: EntityTransaction?= null
                try {
                    tx = emt.transaction
                    tx.begin()
                    emt.merge(transaction)
                    tx.commit()
                } catch (e: RuntimeException) {
                    if (tx != null && tx.isActive) {
                        tx.rollback()
                    }
                } finally {
                    emt.close()
                }

                nextMode = LIST
                addMessage("process_action_executed", "Cancel Retail Transaction", "Retail Transaction")
            }
        }

        if (em.isOpen) {
            em.close()
        }
    }
}