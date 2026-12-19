package com.example.kursinisapi.repository;

import com.example.kursinisapi.enums.ServiceType;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.Service;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Integer> {

    @Query("SELECT s FROM Service s JOIN FETCH s.company LEFT JOIN FETCH s.species WHERE (:type IS NULL OR s.type = :type)")
    List<Service> findAllWithCompanyAndSpecies(@Param("type") ServiceType type);

    @Query("SELECT s FROM Service s JOIN FETCH s.company LEFT JOIN FETCH s.species "
            + "WHERE s.company = :company")
    List<Service> findByCompanyWithSpecies(@Param("company") Company company);

    @Query("SELECT s FROM Service s LEFT JOIN FETCH s.species WHERE s.id = :id")
    Optional<Service> findByIdWithSpecies(@Param("id") int id);
}
