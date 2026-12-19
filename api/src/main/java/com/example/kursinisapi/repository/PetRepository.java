package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Pet;
import com.example.kursinisapi.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Integer> {

    @Query("SELECT p FROM Pet p WHERE p.owner = :owner ORDER BY p.name")
    List<Pet> findByOwner(@Param("owner") User owner);
}
