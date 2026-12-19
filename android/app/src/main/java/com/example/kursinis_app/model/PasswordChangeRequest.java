package com.example.kursinis_app.model;

public class PasswordChangeRequest {

    private final String currentPassword;
    private final String newPassword;

    public PasswordChangeRequest(String currentPassword, String newPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
    }
}
