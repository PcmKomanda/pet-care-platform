package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.VacationPeriod;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VacationPeriodRepository extends JpaRepository<VacationPeriod, Integer> {

    @Query("SELECT v FROM VacationPeriod v WHERE v.company = :company ORDER BY v.startDate")
    List<VacationPeriod> findByCompany(@Param("company") Company company);
}
