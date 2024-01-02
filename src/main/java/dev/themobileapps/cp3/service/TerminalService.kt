package dev.themobileapps.cp3.service

import dev.themobileapps.cp3.model.Terminal
import org.openxava.jpa.XPersistence

class TerminalService {

    fun getDefaultExitTerminal(): Terminal? {
        var result: Terminal? = null

        var terminalCode = SystemParameterService().getParameterValue("Default Exit Terminal")
        if (terminalCode != null) {
            result = getTerminalByCode(terminalCode)
        }
        return result
    }

    fun getTerminalByCode(code: String): Terminal? {
        var result: Terminal? = null
        val em = XPersistence.createManager()

        val query = em.createQuery(
            """
                SELECT t 
                FROM Terminal t
                WHERE t.code = :code
            """.trimIndent(),
            Terminal::class.java
        )
        query.setParameter("code", code)
        val terminals = query.resultList
        for (terminal in terminals) {
            result = terminal
            break
        }

        if (em.isOpen) {
            em.close()
        }
        return result
    }
}