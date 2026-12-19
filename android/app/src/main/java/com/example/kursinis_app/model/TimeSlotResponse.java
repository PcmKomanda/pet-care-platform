package com.example.kursinis_app.model;

public class TimeSlotResponse {

    private int id;
    private double price;
    private int freePlaces;
    private String startDateTime;
    private String endDateTime;
    private boolean isAvailable;

    public int getId() {
        return id;
    }

    public double getPrice() {
        return price;
    }

    public int getFreePlaces() {
        return freePlaces;
    }

    public String getStartDateTime() {
        return startDateTime;
    }

    public String getEndDateTime() {
        return endDateTime;
    }

    public boolean isAvailable() {
        return isAvailable;
    }
}
