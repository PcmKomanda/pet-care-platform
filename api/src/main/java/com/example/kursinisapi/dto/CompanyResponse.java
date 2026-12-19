package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.Company;

import java.time.LocalDateTime;
import java.util.List;

public record CompanyResponse(
        int id,
        String name,
        String description,
        String address,
        String city,
        String phoneNumber,
        String email,
        double averageRating,
        int employeeCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CompanyResponse from(Company company) {
        if (company == null) return null;

        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getDescription(),
                company.getAddress(),
                company.getCity(),
                company.getPhoneNumber(),
                company.getEmail(),
                company.getAverageRating(),
                company.getEmployees().size(),
                company.getCreatedAt(),
                company.getUpdatedAt()
        );
    }

    public static List<CompanyResponse> from(List<Company> companies) {
        if (companies == null) return null;

        return companies.stream()
                .map(CompanyResponse::from)
                .toList();
    }
}
