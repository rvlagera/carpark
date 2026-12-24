package dev.themobileapps.cp3.utility

import org.openxava.jpa.XPersistence
import javax.persistence.EntityManager
import javax.persistence.EntityTransaction
import javax.persistence.criteria.CriteriaBuilder
import javax.persistence.criteria.CriteriaQuery
import javax.persistence.criteria.Root

object EntityUtil {

    fun <T> find(entityClass: Class<T>, id: Int, em: EntityManager? = null): T? {
        val refEm = em ?: XPersistence.createManager()

        val entity = refEm.find(entityClass, id)

        if (em == null && refEm.isOpen) refEm.close()

        return entity
    }

    fun <T> find(entityClass: Class<T>, columnName: String, value: Any, em: EntityManager? = null): T? {
        val refEm = em ?: XPersistence.createManager()

        val criteriaBuilder: CriteriaBuilder = refEm.criteriaBuilder
        val query: CriteriaQuery<T> = criteriaBuilder.createQuery(entityClass)
        val root: Root<T> = query.from(entityClass)

        query.select(root).where(criteriaBuilder.equal(root.get<String>(columnName), value))

        val criteriaQuery = refEm.createQuery(query)
        criteriaQuery.maxResults = 1
        val result = criteriaQuery.resultList.firstOrNull()

        if (em == null && refEm.isOpen) refEm.close()

        return result
    }

    fun getEntityIds(entityName: String, conditions: Map<String, Any>, orderBy: String? = null): List<Int> {
        val result = mutableListOf<Int>()

        val em = XPersistence.createManager()

        val values = mutableListOf<Any>()
        var queryString =
            "SELECT e.id " +
            "FROM ${entityName} e "
        var first = true
        for ((key, value) in conditions) {
            values.add(value)
            queryString += "${(if (first) "WHERE " else "AND ")} ${key.replace("__", "e.")} ?${values.size} "
            first = false
        }
        queryString += if (!orderBy.isNullOrBlank()) {
            "ORDER BY ${orderBy.replace("__", "e.")}"
        } else {
            "ORDER BY e.id"
        }
        val query = em.createQuery(queryString, Integer::class.java)
        for (i in values.indices) {
            query.setParameter(i + 1, values[i])
        }
        val entityIds = query.resultList
        for (entityId in entityIds) {
            result.add(entityId.toInt())
        }

        if (em.isOpen) em.close()

        return result
    }

    fun saveRecord(entity: Any?) {
        val emt = XPersistence.createManager()
        var tx: EntityTransaction? = null
        try {
            tx = emt.transaction
            tx.begin()
            emt.persist(entity)
            tx.commit()
        } catch (e: RuntimeException) {
            if (tx != null && tx.isActive) {
                tx.rollback()
            }
        } finally {
            if (emt.isOpen) emt.close()
        }
    }

    fun updateRecord(entity: Any) {
        val emt = XPersistence.createManager()
        var tx: EntityTransaction? = null
        try {
            tx = emt.transaction
            tx.begin()
            emt.merge(entity)
            tx.commit()
        } catch (e: RuntimeException) {
            if (tx != null && tx.isActive) {
                tx.rollback()
            }
        } finally {
            if (emt.isOpen) emt.close()
        }
    }

    fun deleteRecord(entity: Any?) {
        val emt = XPersistence.createManager()
        var tx: EntityTransaction? = null
        try {
            tx = emt.transaction
            tx.begin()
            val managedEntity = emt.merge(entity)
            emt.remove(managedEntity)
            tx.commit()
        } catch (e: RuntimeException) {
            if (tx != null && tx.isActive) {
                tx.rollback()
            }
        } finally {
            if (emt.isOpen) emt.close()
        }
    }

    fun <T> isUniqueDocumentNo(entityClass: Class<T>, documentNo: String): Boolean {
        return find(entityClass, "documentNo", documentNo) == null
    }

}