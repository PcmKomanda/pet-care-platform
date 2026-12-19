package com.example.kursinisapi.dto;

public record HealthResponse(String status) {
    public static HealthResponse up() {
        return new HealthResponse("UP");
    }
}
