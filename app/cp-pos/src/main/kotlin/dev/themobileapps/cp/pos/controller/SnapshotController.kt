package dev.themobileapps.cp.pos.controller

import dev.themobileapps.cp.core.model.RetailSnapshot
import dev.themobileapps.cp.core.service.RetailSnapshotService
import dev.themobileapps.cp.pos.config.AppProperties
import dev.themobileapps.cp.pos.service.CustomerDisplayService
import dev.themobileapps.cp.pos.view.PaymentView
import dev.themobileapps.cp.pos.view.SnapshotView
import dev.themobileapps.cp.pos.view.OffsitePosView
import dev.themobileapps.cp.pos.view.ParentPosView
import org.springframework.stereotype.Controller

@Controller
class SnapshotController(
    private val properties: AppProperties,
    private val retailSnapshotService: RetailSnapshotService,
    private val customerDisplayService: CustomerDisplayService
) {

    fun getRetailSnapshot(retailSnapshotId: Int): RetailSnapshot? {
        return retailSnapshotService.getRetailSnapshot(retailSnapshotId)
    }

    fun nextStage(view: SnapshotView, parentView: ParentPosView) {
        val transaction = parentView.posInfo.transaction
        if (transaction != null) {
            transaction.plateNo = view.txtPlateNo.text
        }
        parentView.frame.isEnabled = true
        PaymentView(parentView)
        view.frame.dispose()
    }

    fun cancelTransaction(view: SnapshotView, parentView: ParentPosView) {
        parentView.posInfo.transaction = null
        parentView.posInfo.updateStatusIfCanceled = false
        parentView.frame.isEnabled = true
        view.frame.dispose()

        customerDisplayService.clearDisplay()
    }

}