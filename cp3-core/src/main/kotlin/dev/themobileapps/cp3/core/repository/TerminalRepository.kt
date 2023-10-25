package dev.themobileapps.cp3.core.repository

import dev.themobileapps.cp3.core.model.Terminal
import org.springframework.data.jpa.repository.JpaRepository

interface TerminalRepository : JpaRepository<Terminal, Int> {

    fun findFirstByCode(code: String): Terminal

}