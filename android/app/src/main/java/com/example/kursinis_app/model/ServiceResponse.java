package com.example.kursinis_app.model;

import java.util.List;

public class ServiceResponse {

    private int id;
    private String name;
    private String description;
    private String type;
    private int durationMinutes;
    private List<String> species;
    private CompanySummary company;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public CompanySummary getCompany() {
        return company;
    }

    public List<String> getSpecies() {
        return species;
    }
}
