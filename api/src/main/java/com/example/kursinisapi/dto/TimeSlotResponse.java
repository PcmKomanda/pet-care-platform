package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.ReservationStatus;
import com.example.kursinisapi.model.ServiceTimeSlot;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record TimeSlotResponse(
        int id,
        BigDecimal price,
        int maxAnimals,
        int reservedCount,
        int freePlaces,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        boolean isAvailable,
        ServiceSummary service,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TimeSlotResponse from(ServiceTimeSlot timeSlot) {
        if (timeSlot == null) return null;

        int reservedCount = countReserved(timeSlot);

        return new TimeSlotResponse(
                timeSlot.getId(),
                timeSlot.getPrice(),
                timeSlot.getMaxAnimals(),
                reservedCount,
                Math.max(0, timeSlot.getMaxAnimals() - reservedCount),
                timeSlot.getStartDateTime(),
                timeSlot.getEndDateTime(),
                timeSlot.isAvailable(),
                ServiceSummary.from(timeSlot.getService()),
                timeSlot.getCreatedAt(),
                timeSlot.getUpdatedAt()
        );
    }

    public static List<TimeSlotResponse> from(List<ServiceTimeSlot> timeSlots) {
        if (timeSlots == null) return null;

        return timeSlots.stream()
                .map(TimeSlotResponse::from)
                .toList();
    }

    private static int countReserved(ServiceTimeSlot timeSlot) {
        return (int) timeSlot.getReservations().stream()
                .filter(reservation -> reservation.getStatus() != ReservationStatus.CANCELLED
                        && reservation.getStatus() != ReservationStatus.REJECTED)
                .count();
    }
}
