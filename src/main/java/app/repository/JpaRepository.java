package app.repository;

import app.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.function.Consumer;

public abstract class JpaRepository<T> {

    private final Class<T> entityClass;

    protected JpaRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public void save(T entity) {
        inTransaction(em -> em.persist(entity));
    }

    public T findById(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.find(entityClass, id);
        } finally {
            em.close();
        }
    }

    public List<T> findAll() {
        return many(entityClass, "SELECT e FROM " + entityClass.getSimpleName() + " e");
    }

    public void update(T entity) {
        inTransaction(em -> em.merge(entity));
    }

    public void delete(T entity) {
        inTransaction(em -> em.remove(em.merge(entity)));
    }

    public T findByIdFetching(int id, String... relations) {
        return first(fetchQuery(" WHERE e.id = :id", relations), "id", id);
    }

    public List<T> findAllFetching(String... relations) {
        return many(fetchQuery("", relations));
    }

    private String fetchQuery(String suffix, String... relations) {
        StringBuilder jpql = new StringBuilder("SELECT e FROM " + entityClass.getSimpleName() + " e");
        for (String relation : relations) {
            jpql.append(" LEFT JOIN FETCH e.").append(relation);
        }
        return jpql.append(suffix).toString();
    }

    protected List<T> many(String jpql, Object... nameValuePairs) {
        return many(entityClass, jpql, nameValuePairs);
    }

    protected <R> List<R> many(Class<R> type, String jpql, Object... nameValuePairs) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return bind(em.createQuery(jpql, type), nameValuePairs).getResultList();
        } finally {
            em.close();
        }
    }

    protected T single(String jpql, Object... nameValuePairs) {
        return single(entityClass, jpql, nameValuePairs);
    }

    protected <R> R single(Class<R> type, String jpql, Object... nameValuePairs) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return bind(em.createQuery(jpql, type), nameValuePairs).getSingleResult();
        } finally {
            em.close();
        }
    }

    protected T first(String jpql, Object... nameValuePairs) {
        return first(entityClass, jpql, nameValuePairs);
    }

    protected <R> R first(Class<R> type, String jpql, Object... nameValuePairs) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<R> result = bind(em.createQuery(jpql, type), nameValuePairs)
                    .setMaxResults(1)
                    .getResultList();
            return result.isEmpty() ? null : result.get(0);
        } finally {
            em.close();
        }
    }

    protected void inTransaction(Consumer<EntityManager> work) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            em.getTransaction().begin();
            work.accept(em);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    private static <R> TypedQuery<R> bind(TypedQuery<R> query, Object... nameValuePairs) {
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            query.setParameter((String) nameValuePairs[i], nameValuePairs[i + 1]);
        }
        return query;
    }
}
