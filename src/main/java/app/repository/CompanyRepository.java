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

    public Company findByIdWithReviews(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<Company> companies = em
                    .createQuery("SELECT c FROM Company c LEFT JOIN FETCH c.reviews WHERE c.id = :id",
                            Company.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return companies.isEmpty() ? null : companies.get(0);
        } finally {
            em.close();
        }
    }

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

    public Company findByIdWithProfileComments(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<Company> companies = em
                    .createQuery("SELECT c FROM Company c LEFT JOIN FETCH c.profileComments WHERE c.id = :id",
                            Company.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return companies.isEmpty() ? null : companies.get(0);
        } finally {
            em.close();
        }
    }
}
