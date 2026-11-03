package app.model;

import java.time.LocalDateTime;

public class Company {
    private int id;
    private String name;
    private String description;
    private String address;
    private String phoneNumber;
    private String email;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Company(String name, String description, String address, String phoneNumber, String email) {
        validateCompanyData(name, address, phoneNumber, email);
        this.name = name;
        this.description = description;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Company(int id, String name, String description, String address, String phoneNumber, String email, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateCompanyData(name, address, phoneNumber, email);
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated date cannot be before created date.");
        }
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private void validateCompanyData(String name, String address, String phoneNumber, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Company name cannot be empty.");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Company address cannot be empty.");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Company phone number cannot be empty.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Company email cannot be empty.");
        }

    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void updateDetails(String name, String description, String address, String phoneNumber, String email) {
        validateCompanyData(name, address, phoneNumber, email);
        this.name = name;
        this.description = description;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }
}
