package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.ReservationStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ReservationRequest {
    private Integer petId;
    private Integer serviceTimeSlotId;
    private Integer caretakerId;
    private BigDecimal bookedPrice;
    private ReservationStatus status;
}
