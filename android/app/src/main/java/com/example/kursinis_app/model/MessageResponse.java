package com.example.kursinis_app.model;

public class MessageResponse {

    private int id;
    private String content;
    private UserResponse sender;
    private UserResponse receiver;
    private int reservationId;
    private String sentAt;
    private String readAt;

    public int getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public UserResponse getSender() {
        return sender;
    }

    public UserResponse getReceiver() {
        return receiver;
    }

    public int getReservationId() {
        return reservationId;
    }

    public String getSentAt() {
        return sentAt;
    }

    public String getReadAt() {
        return readAt;
    }
}
