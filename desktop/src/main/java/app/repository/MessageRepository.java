package app.repository;

import app.model.Message;
import app.model.Reservation;
import app.model.User;

import java.util.List;

public class MessageRepository extends JpaRepository<Message> {

    public MessageRepository() {
        super(Message.class);
    }

    public List<Message> findByReservationWithDetails(Reservation reservation) {
        return many("SELECT m FROM Message m"
                        + " JOIN FETCH m.sender"
                        + " JOIN FETCH m.receiver"
                        + " WHERE m.reservation = :reservation"
                        + " ORDER BY m.sentAt",
                "reservation", reservation);
    }

    public List<Message> findByParticipantWithDetails(User participant) {
        return many("SELECT m FROM Message m"
                        + " JOIN FETCH m.sender"
                        + " JOIN FETCH m.receiver"
                        + " JOIN FETCH m.reservation r"
                        + " JOIN FETCH r.serviceTimeSlot ts"
                        + " JOIN FETCH ts.service s"
                        + " LEFT JOIN FETCH s.company c"
                        + " LEFT JOIN FETCH c.manager"
                        + " WHERE m.sender = :participant OR m.receiver = :participant"
                        + " ORDER BY r.id, m.sentAt",
                "participant", participant);
    }
}
