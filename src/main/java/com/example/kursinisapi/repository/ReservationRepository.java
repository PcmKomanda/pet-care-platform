package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

    @Query("SELECT DISTINCT r FROM Reservation r"
            + " JOIN FETCH r.pet"
            + " JOIN FETCH r.customer"
            + " LEFT JOIN FETCH r.caretaker"
            + " LEFT JOIN FETCH r.serviceReport"
            + " LEFT JOIN FETCH r.reviews rv"
            + " LEFT JOIN FETCH rv.author"
            + " JOIN FETCH r.serviceTimeSlot ts"
            + " JOIN FETCH ts.service s"
            + " LEFT JOIN FETCH s.company"
            + " WHERE r.customer = :customer"
            + " ORDER BY ts.startDateTime")
    List<Reservation> findByCustomerWithDetails(@Param("customer") User customer);

    @Query("SELECT r FROM Reservation r"
            + " JOIN FETCH r.pet"
            + " JOIN FETCH r.customer"
            + " JOIN FETCH r.serviceTimeSlot ts"
            + " JOIN FETCH ts.service s"
            + " LEFT JOIN FETCH s.company"
            + " WHERE r.caretaker = :caretaker"
            + " ORDER BY ts.startDateTime")
    List<Reservation> findByCaretakerWithDetails(@Param("caretaker") User caretaker);

    @Query("SELECT r FROM Reservation r"
            + " JOIN FETCH r.pet"
            + " JOIN FETCH r.customer"
            + " LEFT JOIN FETCH r.caretaker"
            + " JOIN FETCH r.serviceTimeSlot ts"
            + " JOIN FETCH ts.service s"
            + " LEFT JOIN FETCH s.company"
            + " WHERE r.id = :id")
    Optional<Reservation> findByIdWithDetails(@Param("id") int id);
}
