package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.Review;
import com.example.kursinisapi.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    @Query("SELECT r FROM Review r"
            + " LEFT JOIN FETCH r.reviewedUser"
            + " LEFT JOIN FETCH r.reviewedCompany"
            + " JOIN FETCH r.reservation res"
            + " JOIN FETCH res.serviceTimeSlot ts"
            + " JOIN FETCH ts.service"
            + " WHERE r.author = :author"
            + " ORDER BY r.createdAt DESC")
    List<Review> findByAuthorWithDetails(@Param("author") User author);

    @Query("SELECT r FROM Review r"
            + " JOIN FETCH r.author"
            + " LEFT JOIN FETCH r.reviewedUser"
            + " LEFT JOIN FETCH r.reviewedCompany"
            + " JOIN FETCH r.reservation res"
            + " JOIN FETCH res.serviceTimeSlot ts"
            + " JOIN FETCH ts.service"
            + " WHERE (r.reviewedCompany = :company"
            + "   OR r.reviewedUser.employerCompany = :company)"
            + " ORDER BY r.createdAt DESC")
    List<Review> findByCompanyWithDetails(@Param("company") Company company);
}
