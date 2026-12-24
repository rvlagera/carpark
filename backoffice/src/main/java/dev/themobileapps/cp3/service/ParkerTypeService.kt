package dev.themobileapps.cp3.service

import dev.themobileapps.cp3.model.ParkerType
import org.openxava.jpa.XPersistence

class ParkerTypeService {

    fun getParkerTypeByCode(code: String): ParkerType? {
        var result: ParkerType? = null
        val em = XPersistence.createManager()

        val query = em.createQuery(
            """
                SELECT t 
                FROM Terminal t
                WHERE t.code = :code
            """.trimIndent(),
            ParkerType::class.java
        )
        query.setParameter("code", code)
        val parkerTypes = query.resultList
        for (parkerType in parkerTypes) {
            result = parkerType
            break
        }
        return result
    }

}