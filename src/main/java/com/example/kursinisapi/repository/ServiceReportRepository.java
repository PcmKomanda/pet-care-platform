package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.ServiceReport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceReportRepository extends JpaRepository<ServiceReport, Integer> {

    @Query("SELECT r FROM ServiceReport r WHERE r.reservation.id = :id")
    Optional<ServiceReport> findByReservationId(@Param("id") int reservationId);
}
