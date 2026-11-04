package app.repository;

import app.util.JpaUtil;
import app.model.Company;
import app.model.Service;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ServiceRepository extends JpaRepository<Service> {

    public ServiceRepository() {
        super(Service.class);
    }

    public List<Service> findAllWithCompanyAndSpecies() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT s FROM Service s JOIN FETCH s.company LEFT JOIN FETCH s.species",
                            Service.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Service> findByCompanyWithSpecies(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT s FROM Service s JOIN FETCH s.company LEFT JOIN FETCH s.species "
                                    + "WHERE s.company = :company",
                            Service.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Service> findByCompanyWithTimeSlots(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT s FROM Service s LEFT JOIN FETCH s.timeSlots "
                                    + "WHERE s.company = :company",
                            Service.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Service findByIdWithSpeciesAndPerformers(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            Service service = em.createQuery(
                            "SELECT s FROM Service s LEFT JOIN FETCH s.species WHERE s.id = :id",
                            Service.class)
                    .setParameter("id", id)
                    .getSingleResult();
            em.createQuery("SELECT s FROM Service s LEFT JOIN FETCH s.performers WHERE s.id = :id",
                            Service.class)
                    .setParameter("id", id)
                    .getSingleResult();
            return service;
        } finally {
            em.close();
        }
    }
}
