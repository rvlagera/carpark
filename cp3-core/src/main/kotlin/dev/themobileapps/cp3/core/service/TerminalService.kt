package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.repository.TerminalRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class TerminalService @Autowired constructor(
    val repository: TerminalRepository
){

    fun getTerminal(code: String?): Terminal? {
        if (code == null) return null

        return try {
            repository.findFirstByCode(code)
        } catch (e: EmptyResultDataAccessException) {
            null
        }
    }

    fun getTerminal(terminalId: Int?): Terminal? {
        if (terminalId == null) return null

        return repository.findByIdOrNull(terminalId)
    }

    fun save(terminal: Terminal): Terminal {
        return repository.save(terminal)
    }

}