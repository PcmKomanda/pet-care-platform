package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.ServicePhoto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServicePhotoRepository extends JpaRepository<ServicePhoto, Integer> {
}
