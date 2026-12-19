package com.example.kursinisapi.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageRequest {
    private Integer reservationId;
    private Integer receiverId;
    private String content;
}
