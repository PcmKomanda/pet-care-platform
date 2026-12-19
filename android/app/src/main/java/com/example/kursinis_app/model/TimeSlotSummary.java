package com.example.kursinis_app.model;

public class TimeSlotSummary {

    private double price;
    private String startDateTime;
    private String endDateTime;
    private ServiceSummary service;

    public double getPrice() {
        return price;
    }

    public String getStartDateTime() {
        return startDateTime;
    }

    public String getEndDateTime() {
        return endDateTime;
    }

    public ServiceSummary getService() {
        return service;
    }
}
