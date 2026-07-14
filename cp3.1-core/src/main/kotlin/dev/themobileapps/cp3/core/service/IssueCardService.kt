package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailEntry
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class IssueCardService(
    private val terminalService: TerminalService,
    private val userAccessService: UserAccessService,
    private val retailEntryService: RetailEntryService,
    private val utilityService: UtilityService
) {

    fun issueCard(terminalCode: String, username: String, cardUid: String, plateNo: String) {
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            val retailEntry = RetailEntry()
            retailEntry.terminal = terminal
            retailEntry.timeOfEntry = utilityService.getNow().withSecond(0).withNano(0)
            retailEntry.cardUid = cardUid
            retailEntry.plateNo = plateNo
            retailEntry.user = userAccess
            retailEntryService.save(retailEntry)
        }

    }
}