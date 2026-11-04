package app.repository;

import app.enums.ReservationStatus;
import app.model.Company;
import app.model.Service;
import app.model.ServiceTimeSlot;
import app.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;

public class ServiceTimeSlotRepository extends JpaRepository<ServiceTimeSlot> {

    public ServiceTimeSlotRepository() {
        super(ServiceTimeSlot.class);
    }

    public List<ServiceTimeSlot> findByCompany(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT t FROM ServiceTimeSlot t JOIN FETCH t.service s "
                                    + "WHERE s.company = :company ORDER BY t.startDateTime",
                            ServiceTimeSlot.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<ServiceTimeSlot> findBookableByService(Service service) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<ServiceTimeSlot> slots = em.createQuery(
                            "SELECT t FROM ServiceTimeSlot t JOIN FETCH t.service "
                                    + "LEFT JOIN FETCH t.reservations "
                                    + "WHERE t.service = :service AND t.isAvailable = true "
                                    + "AND t.startDateTime > :now ORDER BY t.startDateTime",
                            ServiceTimeSlot.class)
                    .setParameter("service", service)
                    .setParameter("now", LocalDateTime.now())
                    .getResultList();
            em.createQuery("SELECT s FROM Service s LEFT JOIN FETCH s.species WHERE s.id = :id",
                            Service.class)
                    .setParameter("id", service.getId())
                    .getSingleResult();
            return slots;
        } finally {
            em.close();
        }
    }

    public List<Object[]> findPriceRanges() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT t.service.id, MIN(t.price), MAX(t.price) "
                                    + "FROM ServiceTimeSlot t "
                                    + "WHERE t.isAvailable = true AND t.startDateTime > :now "
                                    + "AND (SELECT COUNT(r) FROM Reservation r "
                                    + "WHERE r.serviceTimeSlot = t AND r.status <> :cancelled "
                                    + "AND r.status <> :rejected) < t.maxAnimals "
                                    + "GROUP BY t.service.id",
                            Object[].class)
                    .setParameter("now", LocalDateTime.now())
                    .setParameter("cancelled", ReservationStatus.CANCELLED)
                    .setParameter("rejected", ReservationStatus.REJECTED)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public ServiceTimeSlot findByIdWithServiceAndReservations(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT t FROM ServiceTimeSlot t JOIN FETCH t.service "
                                    + "LEFT JOIN FETCH t.reservations WHERE t.id = :id",
                            ServiceTimeSlot.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
