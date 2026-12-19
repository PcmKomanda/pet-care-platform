package com.example.kursinis_app.model;

public class CompanyResponse {

    private String name;
    private String description;
    private String address;
    private String city;
    private String phoneNumber;
    private String email;
    private double averageRating;
    private int employeeCount;

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }
}
