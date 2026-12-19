package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.Company;

public record CompanySummary(
        int id,
        String name,
        String description,
        String address,
        String city,
        String phoneNumber,
        String email
) {
    public static CompanySummary from(Company company) {
        if (company == null) {
            return null;
        }

        return new CompanySummary(
                company.getId(),
                company.getName(),
                company.getDescription(),
                company.getAddress(),
                company.getCity(),
                company.getPhoneNumber(),
                company.getEmail()
        );
    }
}
