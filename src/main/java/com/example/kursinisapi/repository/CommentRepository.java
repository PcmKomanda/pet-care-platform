package com.example.kursinisapi.repository;

import com.example.kursinisapi.model.Comment;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Integer> {

    @Query("SELECT c FROM Comment c"
            + " JOIN FETCH c.author"
            + " LEFT JOIN FETCH c.parentComment"
            + " WHERE c.company = :company"
            + " ORDER BY c.createdAt")
    List<Comment> findByCompanyWithDetails(@Param("company") Company company);

    @Query("SELECT c FROM Comment c"
            + " JOIN FETCH c.author"
            + " LEFT JOIN FETCH c.parentComment"
            + " WHERE c.profileOwner = :profileOwner"
            + " ORDER BY c.createdAt")
    List<Comment> findByProfileOwnerWithDetails(@Param("profileOwner") User profileOwner);

    @Query("SELECT c FROM Comment c LEFT JOIN FETCH c.replies WHERE c.id = :id")
    Optional<Comment> findByIdWithReplies(@Param("id") int id);
}
