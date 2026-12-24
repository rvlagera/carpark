package dev.themobileapps.cp.pos.component

import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicBoolean

@Component
class ProcessingStateComponent {

    val processingInProgress = AtomicBoolean(false)

}