package com.mycompany.barbermanagement.repository;

import com.mycompany.barbermanagement.JPAUtil;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

/**
 * Basic CRUD for any entity. Extend it for each model:
 * <pre>public class BarberRepository extends GenericRepository&lt;Barber, Long&gt; { ... }</pre>
 *
 * @param <T>  the entity class
 * @param <ID> the type of its primary key
 */
public class GenericRepository<T, ID> {

    private final Class<T> entityClass;

    public GenericRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /** Inserts a new row. The entity gets its generated id. */
    public T save(T entity) {
        return inTransaction(em -> {
            em.persist(entity);
            return entity;
        });
    }

    /** Updates an existing row and returns the managed copy. */
    public T update(T entity) {
        return inTransaction(em -> em.merge(entity));
    }

    public Optional<T> findById(ID id) {
        return read(em -> Optional.ofNullable(em.find(entityClass, id)));
    }

    public List<T> findAll() {
        return read(em -> {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<T> query = cb.createQuery(entityClass);
            Root<T> root = query.from(entityClass);
            return em.createQuery(query.select(root)).getResultList();
        });
    }

    public long count() {
        return read(em -> {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Long> query = cb.createQuery(Long.class);
            query.select(cb.count(query.from(entityClass)));
            return em.createQuery(query).getSingleResult();
        });
    }

    /** @return true if a row was deleted, false if no row had that id */
    public boolean deleteById(ID id) {
        return inTransaction(em -> {
            T entity = em.find(entityClass, id);
            if (entity == null) {
                return false;
            }
            em.remove(entity);
            return true;
        });
    }

    /** Runs a read-only query and always closes the EntityManager. Use it in subclasses too. */
    protected <R> R read(Function<EntityManager, R> work) {
        EntityManager em = JPAUtil.em();
        try {
            return work.apply(em);
        } finally {
            em.close();
        }
    }

    /** Runs work in a transaction: commit on success, rollback if anything throws. */
    protected <R> R inTransaction(Function<EntityManager, R> work) {
        EntityManager em = JPAUtil.em();
        try {
            em.getTransaction().begin();
            R result = work.apply(em);
            em.getTransaction().commit();
            return result;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
