package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.model.RetailSnapshot
import dev.themobileapps.cp3.core.service.RetailSnapshotService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.PaymentView
import dev.themobileapps.cp3.pos.view.SnapshotView
import dev.themobileapps.cp3.pos.view.TestPosView
import org.springframework.stereotype.Controller

@Controller
class SnapshotController(
    private val properties: AppProperties,
    private val retailSnapshotService: RetailSnapshotService
) {

    fun getRetailSnapshot(retailSnapshotId: Int): RetailSnapshot? {
        return retailSnapshotService.getRetailSnapshot(retailSnapshotId)
    }

    fun nextStage(view: SnapshotView, parentView: TestPosView) {
        val transaction = parentView.posInfo.transaction
        if (transaction != null) {
            transaction.plateNo = view.txtPlateNo.text
        }
        parentView.frame.isEnabled = true
        PaymentView(parentView)
        view.frame.dispose()
    }
}