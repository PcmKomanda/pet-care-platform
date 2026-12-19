package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.ReservationStatus;
import com.example.kursinisapi.model.Reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReservationResponse(
        int id,
        BigDecimal bookedPrice,
        ReservationStatus status,
        String cancellationReason,
        PetResponse pet,
        TimeSlotSummary timeSlot,
        UserResponse customer,
        UserResponse caretaker,
        Integer serviceReportId,
        int reviewCount,
        int messageCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ReservationResponse from(Reservation reservation) {
        if (reservation == null) return null;

        return new ReservationResponse(
                reservation.getId(),
                reservation.getBookedPrice(),
                reservation.getStatus(),
                reservation.getCancellationReason(),
                PetResponse.from(reservation.getPet()),
                TimeSlotSummary.from(reservation.getServiceTimeSlot()),
                UserResponse.from(reservation.getCustomer()),
                UserResponse.from(reservation.getCaretaker()),
                reservation.getServiceReport() == null ? null : reservation.getServiceReport().getId(),
                reservation.getReviews().size(),
                reservation.getMessages().size(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }

    public static List<ReservationResponse> from(List<Reservation> reservations) {
        if (reservations == null) return null;

        return reservations.stream()
                .map(ReservationResponse::from)
                .toList();
    }
}
