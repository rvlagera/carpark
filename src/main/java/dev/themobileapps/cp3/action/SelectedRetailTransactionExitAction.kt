package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.enums.RetailTransactionStatus
import dev.themobileapps.cp3.model.RetailTransaction
import org.openxava.actions.TabBaseAction
import org.openxava.jpa.XPersistence
import java.lang.RuntimeException
import javax.persistence.EntityTransaction

class SelectedRetailTransactionExitAction  : TabBaseAction() {
    override fun execute() {
        val em = XPersistence.createManager()

        val selectedItems = selectedKeys
        if (selectedItems != null) {
            for (item in selectedItems) {
                val transactionId = item["id"] as Int
                val transaction = em.find(RetailTransaction::class.java, transactionId)
                if (transaction != null) {
                    if (transaction.status == RetailTransactionStatus.Paid ||
                        transaction.status == RetailTransactionStatus.Complimentary) {
                        transaction.status = RetailTransactionStatus.Exited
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
                    }
                }
            }
        }

        tab.deselectAll()
        resetDescriptionsCache()
        addMessage("process_action_executed", "Exit Retail Transaction", "Retail Transaction")

        if (em.isOpen) {
            em.close()
        }
    }
}