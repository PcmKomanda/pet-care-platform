package app.repository;

import app.model.Company;
import app.model.Service;
import app.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ServiceRepository extends JpaRepository<Service> {

    public ServiceRepository() {
        super(Service.class);
    }

    public List<Service> findAllWithCompanyAndSpecies() {
        return many("SELECT s FROM Service s JOIN FETCH s.company LEFT JOIN FETCH s.species");
    }

    public List<Service> findAllWithCompanySpeciesAndTimeSlots() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<Service> services = em.createQuery(
                            "SELECT s FROM Service s JOIN FETCH s.company LEFT JOIN FETCH s.species",
                            Service.class)
                    .getResultList();
            if (!services.isEmpty()) {
                // Both queries share one persistence context, so the fetched
                // time slots land on the same instances that get returned.
                em.createQuery(
                                "SELECT s FROM Service s LEFT JOIN FETCH s.timeSlots WHERE s IN :services",
                                Service.class)
                        .setParameter("services", services)
                        .getResultList();
            }
            return services;
        } finally {
            em.close();
        }
    }

    public List<Service> findByCompanyWithSpecies(Company company) {
        return many("SELECT s FROM Service s JOIN FETCH s.company LEFT JOIN FETCH s.species "
                        + "WHERE s.company = :company",
                "company", company);
    }

    public List<Service> findByCompanyWithTimeSlots(Company company) {
        return many("SELECT s FROM Service s LEFT JOIN FETCH s.timeSlots "
                        + "WHERE s.company = :company",
                "company", company);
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
