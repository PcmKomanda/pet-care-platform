package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Message;
import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {

    @Query("SELECT m FROM Message m"
            + " JOIN FETCH m.sender"
            + " JOIN FETCH m.receiver"
            + " WHERE m.reservation = :reservation"
            + " ORDER BY m.sentAt")
    List<Message> findByReservationWithDetails(@Param("reservation") Reservation reservation);

    @Query("SELECT m FROM Message m"
            + " JOIN FETCH m.sender"
            + " JOIN FETCH m.receiver"
            + " JOIN FETCH m.reservation r"
            + " WHERE m.sender = :participant OR m.receiver = :participant"
            + " ORDER BY r.id, m.sentAt")
    List<Message> findByParticipantWithDetails(@Param("participant") User participant);
}
