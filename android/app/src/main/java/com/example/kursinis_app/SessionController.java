package com.example.kursinis_app;

import com.example.kursinis_app.model.UserResponse;

/**
 * Holds the auth token and current user for the current process only.
 * Nothing is persisted, so the user must log in again after every app restart.
 */
public class SessionController {

    private static String token;
    private static UserResponse user;

    private SessionController() {
    }

    public static void start(String jwt) {
        token = jwt;
    }

    public static void setUser(UserResponse me) {
        user = me;
    }

    public static UserResponse getUser() {
        return user;
    }

    public static void end() {
        token = null;
        user = null;
    }

    public static boolean isLoggedIn() {
        return token != null;
    }

    public static String getToken() {
        return token;
    }
}
