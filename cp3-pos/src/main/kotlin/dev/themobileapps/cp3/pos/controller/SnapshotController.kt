package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.SnapshotView
import org.springframework.stereotype.Controller

@Controller
class SnapshotController(
    private val properties: AppProperties
) {

    fun nextStage(view: SnapshotView) {

    }
}