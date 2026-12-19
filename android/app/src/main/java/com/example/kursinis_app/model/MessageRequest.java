package com.example.kursinis_app.model;

public class MessageRequest {

    private final int reservationId;
    private final int receiverId;
    private final String content;

    public MessageRequest(int reservationId, int receiverId, String content) {
        this.reservationId = reservationId;
        this.receiverId = receiverId;
        this.content = content;
    }
}
