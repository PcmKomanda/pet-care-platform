package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Company;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Companies are read through the standard finders; they are created and
 * maintained in the desktop application.
 */
@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {
}
