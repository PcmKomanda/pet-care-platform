package com.example.kursinisapi.model;

import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String content;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
    private LocalDateTime editedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    protected Message() {
    }

    public Message(String content, User sender, User receiver, Reservation reservation) {
        LocalDateTime now = LocalDateTime.now();
        validateMessageData(content, sender, receiver, reservation);
        this.content = content;
        this.sender = sender;
        this.receiver = receiver;
        this.reservation = reservation;
        this.sentAt = now;
        this.readAt = null;
        this.editedAt = null;
        sender.addSentMessageReference(this);
        receiver.addReceivedMessageReference(this);
        reservation.addMessageReference(this);
    }

    public Message(int id, String content, LocalDateTime sentAt, LocalDateTime readAt, User sender, User receiver, Reservation reservation) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateMessageData(content, sender, receiver, reservation);
        this.id = id;
        this.content = content;
        this.sentAt = sentAt;
        this.readAt = readAt;
        this.editedAt = null;
        this.sender = sender;
        this.receiver = receiver;
        this.reservation = reservation;
        sender.addSentMessageReference(this);
        receiver.addReceivedMessageReference(this);
        reservation.addMessageReference(this);
    }

    private void validateMessageData(String content, User sender, User receiver, Reservation reservation) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        if (sender == null) {
            throw new IllegalArgumentException("Sender cannot be null.");
        }
        if (receiver == null) {
            throw new IllegalArgumentException("Receiver cannot be null.");
        }
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null.");
        }
    }

    public void markAsRead() {
        if (this.readAt == null) {
            this.readAt = LocalDateTime.now();
        }
    }

    public void editContent(String newContent) {
        if (newContent == null || newContent.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        this.content = newContent;
        this.editedAt = LocalDateTime.now();
    }

    void setReservationReference(Reservation reservation) {
        this.reservation = reservation;
    }

}
