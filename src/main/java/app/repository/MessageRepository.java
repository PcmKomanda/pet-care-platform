package app.repository;

import app.model.Message;
import app.model.Reservation;
import app.model.User;
import app.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class MessageRepository extends JpaRepository<Message> {

    public MessageRepository() {
        super(Message.class);
    }

    public List<Message> findByReservationWithDetails(Reservation reservation) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Message m" +
                                    " JOIN FETCH m.sender" +
                                    " JOIN FETCH m.receiver" +
                                    " WHERE m.reservation = :reservation" +
                                    " ORDER BY m.sentAt", Message.class)
                    .setParameter("reservation", reservation)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Message> findByParticipantWithDetails(User participant) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM Message m" +
                                    " JOIN FETCH m.sender" +
                                    " JOIN FETCH m.receiver" +
                                    " JOIN FETCH m.reservation r" +
                                    " JOIN FETCH r.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service s" +
                                    " LEFT JOIN FETCH s.company" +
                                    " WHERE m.sender = :participant OR m.receiver = :participant" +
                                    " ORDER BY r.id, m.sentAt", Message.class)
                    .setParameter("participant", participant)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
