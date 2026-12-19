package com.example.kursinis_app.model;

public class ReservationRequest {

    private final int petId;
    private final int serviceTimeSlotId;

    public ReservationRequest(int petId, int serviceTimeSlotId) {
        this.petId = petId;
        this.serviceTimeSlotId = serviceTimeSlotId;
    }
}
