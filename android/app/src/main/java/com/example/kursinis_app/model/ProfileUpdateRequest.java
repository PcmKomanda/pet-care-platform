package com.example.kursinis_app.model;

public class ProfileUpdateRequest {

    private final String fullName;
    private final String email;

    public ProfileUpdateRequest(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }
}
