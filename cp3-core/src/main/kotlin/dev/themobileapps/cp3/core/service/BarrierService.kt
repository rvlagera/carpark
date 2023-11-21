package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.BarrierDto
import org.springframework.stereotype.Service
import java.io.File

@Service
class BarrierService {

    fun openBarrier(request: BarrierDto) {
        val filename = request.relayRequestFolder +
                "/relay${request.relayNo}active${request.relayActiveDuration}sec.txt"

        File(filename).writeText("Request on Relay No. ${request.relayNo}")
    }

}