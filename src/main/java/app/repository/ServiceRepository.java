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

    /**
     * Loads all services with their company and supported species fetched, so the
     * associations can be displayed after the EntityManager is closed.
     */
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

    /**
     * Loads the services of one company with species fetched, for the company
     * manager's own services section.
     */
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
}
