package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.WorkHours;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkHoursRepository extends JpaRepository<WorkHours, Integer> {

    @Query("SELECT w FROM WorkHours w LEFT JOIN FETCH w.breaks "
            + "WHERE w.company = :company ORDER BY w.dayOfWeek")
    List<WorkHours> findByCompanyWithBreaks(@Param("company") Company company);
}
