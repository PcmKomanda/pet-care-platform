package com.example.kursinis_app.model;

public class ReservationResponse {

    private int id;
    private double bookedPrice;
    private String status;
    private String cancellationReason;
    private PetResponse pet;
    private TimeSlotSummary timeSlot;
    private UserResponse caretaker;
    private UserResponse customer;

    public int getId() {
        return id;
    }

    public double getBookedPrice() {
        return bookedPrice;
    }

    public String getStatus() {
        return status;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public PetResponse getPet() {
        return pet;
    }

    public TimeSlotSummary getTimeSlot() {
        return timeSlot;
    }

    public UserResponse getCaretaker() {
        return caretaker;
    }

    public UserResponse getCustomer() {
        return customer;
    }
}
