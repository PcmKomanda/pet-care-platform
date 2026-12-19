package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.Message;

import java.time.LocalDateTime;
import java.util.List;

public record MessageResponse(
        int id,
        String content,
        UserResponse sender,
        UserResponse receiver,
        int reservationId,
        LocalDateTime sentAt,
        LocalDateTime readAt,
        LocalDateTime editedAt
) {
    public static MessageResponse from(Message message) {
        if (message == null) return null;

        return new MessageResponse(
                message.getId(),
                message.getContent(),
                UserResponse.from(message.getSender()),
                UserResponse.from(message.getReceiver()),
                message.getReservation() == null ? 0 : message.getReservation().getId(),
                message.getSentAt(),
                message.getReadAt(),
                message.getEditedAt()
        );
    }

    public static List<MessageResponse> from(List<Message> messages) {
        if (messages == null) return null;

        return messages.stream()
                .map(MessageResponse::from)
                .toList();
    }
}
