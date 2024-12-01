package dev.themobileapps.cp3.pos.component

import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicBoolean

@Component
class ProcessingStateComponent {

    val processingInProgress = AtomicBoolean(false)

}