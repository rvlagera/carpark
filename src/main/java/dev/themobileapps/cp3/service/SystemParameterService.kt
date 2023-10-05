package dev.themobileapps.cp3.service

import dev.themobileapps.cp3.model.SystemParameter
import dev.themobileapps.cp3.utility.Common
import org.openxava.jpa.XPersistence
import javax.persistence.EntityManager
import javax.persistence.TypedQuery

class SystemParameterService {
    fun getParameterValue(key: String) : String? {
        var result: String? = null
        val em: EntityManager = XPersistence.createManager()
        var params: List<SystemParameter>? = null

        // check appliesTo user
        val query: TypedQuery<SystemParameter> = em.createQuery(
            "SELECT s " +
                    "FROM SystemParameter s " +
                    "WHERE s.key = :key AND s.appliesTo = :appliesTo") as TypedQuery<SystemParameter>
        query.setParameter("key", key)
        query.setParameter("appliesTo", Common().getCurrentUser())
        return result
    }
}