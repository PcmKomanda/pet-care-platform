package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.AccountStatus;
import com.example.kursinisapi.enums.UserRole;
import com.example.kursinisapi.model.User;

import java.time.LocalDateTime;

public record UserResponse(
        int id,
        String username,
        String fullName,
        String email,
        UserRole role,
        AccountStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        double averageRating,
        CompanySummary employerCompany
) {
    public static UserResponse from(User user) {
        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getAverageRating(),
                CompanySummary.from(user.getEmployerCompany())
        );
    }
}
