package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.ServiceTimeSlot;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TimeSlotSummary(
        int id,
        BigDecimal price,
        int maxAnimals,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        boolean isAvailable,
        ServiceSummary service
) {
    public static TimeSlotSummary from(ServiceTimeSlot timeSlot) {
        if (timeSlot == null) return null;

        return new TimeSlotSummary(
                timeSlot.getId(),
                timeSlot.getPrice(),
                timeSlot.getMaxAnimals(),
                timeSlot.getStartDateTime(),
                timeSlot.getEndDateTime(),
                timeSlot.isAvailable(),
                ServiceSummary.from(timeSlot.getService())
        );
    }
}
