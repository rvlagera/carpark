package dev.themobileapps.cp.core.repository

import dev.themobileapps.cp.core.model.Terminal
import org.springframework.data.jpa.repository.JpaRepository

interface TerminalRepository : JpaRepository<Terminal, Int> {

    fun findFirstByCode(code: String): Terminal

}