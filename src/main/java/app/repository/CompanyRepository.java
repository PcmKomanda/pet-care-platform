package app.repository;

import app.util.JpaUtil;
import app.model.Company;
import app.model.User;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CompanyRepository extends JpaRepository<Company> {

    public CompanyRepository() {
        super(Company.class);
    }

    /**
     * Loads all companies with their manager fetched, so the association can be
     * displayed after the EntityManager is closed (e.g. in table views).
     */
    public List<Company> findAllWithManager() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Company c LEFT JOIN FETCH c.manager", Company.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Loads the company managed by the given user, or null if the user manages none.
     * Services are fetched, because creating a service needs to add a reference
     * to the company's services collection after the EntityManager is closed.
     */
    public Company findByManager(User manager) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<Company> companies = em
                    .createQuery("SELECT c FROM Company c LEFT JOIN FETCH c.services "
                            + "WHERE c.manager = :manager", Company.class)
                    .setParameter("manager", manager)
                    .setMaxResults(1)
                    .getResultList();
            return companies.isEmpty() ? null : companies.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Loads the company managed by the given user with employees fetched, for the
     * employees section. (Employees and services cannot be fetched in the same
     * query - Hibernate forbids fetching two bags at once.)
     */
    public Company findByManagerWithEmployees(User manager) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<Company> companies = em
                    .createQuery("SELECT c FROM Company c LEFT JOIN FETCH c.employees "
                            + "WHERE c.manager = :manager", Company.class)
                    .setParameter("manager", manager)
                    .setMaxResults(1)
                    .getResultList();
            return companies.isEmpty() ? null : companies.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Clears the manager of any company managed by the given user. Needed before
     * deleting a COMPANY_MANAGER user, otherwise the company's FK constraint
     * blocks the delete.
     */
    public void removeManager(User manager) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            em.getTransaction().begin();
            em.createQuery("UPDATE Company c SET c.manager = null WHERE c.manager = :manager")
                    .setParameter("manager", manager)
                    .executeUpdate();
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
