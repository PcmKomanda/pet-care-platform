package app.repository;

import app.util.JpaUtil;
import app.model.Reservation;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ReservationRepository extends JpaRepository<Reservation> {

    public ReservationRepository() {
        super(Reservation.class);
    }

    /**
     * Loads all reservations with their associations fetched, so they can be
     * displayed after the EntityManager is closed.
     */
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
}
