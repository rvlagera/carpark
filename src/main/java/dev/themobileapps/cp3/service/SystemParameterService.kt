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
        var params: ArrayList<SystemParameter>? = null

        // check appliesTo user
        val query: TypedQuery<SystemParameter> = em.createQuery(
            "SELECT s " +
                    "FROM SystemParameter s " +
                    "WHERE s.key = :key AND s.appliesTo = :appliesTo") as TypedQuery<SystemParameter>
        query.setParameter("key", key)
        query.setParameter("appliesTo", Common.getCurrentUser())
        params = query.resultList as ArrayList<SystemParameter>
        for (param in params) {
            result = param.value
            break
        }

        // check appliesTo all (*)
        if (result == null) {
            query.setParameter("key", key)
            query.setParameter("appliesTo", "*")
            params = query.resultList as ArrayList<SystemParameter>
            for (param in params) {
                result = param.value
                break
            }
        }

        if (em.isOpen) em.close()
        return result
    }

}