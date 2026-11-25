package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Service;
import com.example.kursinisapi.model.ServiceTimeSlot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceTimeSlotRepository extends JpaRepository<ServiceTimeSlot, Integer> {

    @Query("SELECT t FROM ServiceTimeSlot t JOIN FETCH t.service "
            + "WHERE t.service = :service ORDER BY t.startDateTime")
    List<ServiceTimeSlot> findByService(@Param("service") Service service);
}
