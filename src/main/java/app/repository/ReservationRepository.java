package app.repository;

import app.util.JpaUtil;
import app.model.Company;
import app.model.Reservation;
import app.model.User;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ReservationRepository extends JpaRepository<Reservation> {

    public ReservationRepository() {
        super(Reservation.class);
    }

    public List<Reservation> findAllWithDetails() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Reservation r" +
                                    " JOIN FETCH r.pet" +
                                    " JOIN FETCH r.customer" +
                                    " LEFT JOIN FETCH r.caretaker" +
                                    " JOIN FETCH r.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service", Reservation.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findByCompanyWithDetails(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Reservation r" +
                                    " JOIN FETCH r.pet" +
                                    " JOIN FETCH r.customer" +
                                    " LEFT JOIN FETCH r.caretaker" +
                                    " LEFT JOIN FETCH r.serviceReport" +
                                    " JOIN FETCH r.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service s" +
                                    " WHERE s.company = :company" +
                                    " ORDER BY ts.startDateTime", Reservation.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findByCustomerWithDetails(User customer) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT DISTINCT r FROM Reservation r" +
                                    " JOIN FETCH r.pet" +
                                    " JOIN FETCH r.customer" +
                                    " LEFT JOIN FETCH r.caretaker" +
                                    " LEFT JOIN FETCH r.serviceReport" +
                                    " LEFT JOIN FETCH r.reviews rv" +
                                    " LEFT JOIN FETCH rv.author" +
                                    " JOIN FETCH r.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service s" +
                                    " LEFT JOIN FETCH s.company c" +
                                    " LEFT JOIN FETCH c.manager" +
                                    " WHERE r.customer = :customer" +
                                    " ORDER BY ts.startDateTime", Reservation.class)
                    .setParameter("customer", customer)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findByCaretakerWithDetails(User caretaker) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Reservation r" +
                                    " JOIN FETCH r.pet" +
                                    " JOIN FETCH r.customer" +
                                    " JOIN FETCH r.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service s" +
                                    " LEFT JOIN FETCH s.company c" +
                                    " LEFT JOIN FETCH c.manager" +
                                    " WHERE r.caretaker = :caretaker" +
                                    " ORDER BY ts.startDateTime", Reservation.class)
                    .setParameter("caretaker", caretaker)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Reservation findByIdWithMessages(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Reservation r" +
                                    " JOIN FETCH r.pet" +
                                    " JOIN FETCH r.customer" +
                                    " LEFT JOIN FETCH r.caretaker" +
                                    " JOIN FETCH r.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service s" +
                                    " LEFT JOIN FETCH s.company c" +
                                    " LEFT JOIN FETCH c.manager" +
                                    " LEFT JOIN FETCH r.messages" +
                                    " WHERE r.id = :id", Reservation.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public Reservation findByIdForCaretakerAssignment(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            Reservation reservation = em.createQuery(
                            "SELECT r FROM Reservation r" +
                                    " JOIN FETCH r.pet" +
                                    " JOIN FETCH r.customer" +
                                    " JOIN FETCH r.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service" +
                                    " LEFT JOIN FETCH r.caretaker" +
                                    " WHERE r.id = :id", Reservation.class)
                    .setParameter("id", id)
                    .getSingleResult();
            User caretaker = reservation.getCaretaker();
            if (caretaker != null) {
                em.createQuery(
                                "SELECT u FROM User u LEFT JOIN FETCH u.assignedReservations "
                                        + "WHERE u.id = :id", User.class)
                        .setParameter("id", caretaker.getId())
                        .getSingleResult();
            }
            return reservation;
        } finally {
            em.close();
        }
    }
}
