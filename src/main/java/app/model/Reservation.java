package app.model;

import app.enums.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Reservation {
    private int id;
    private final BigDecimal bookedPrice;
    private ReservationStatus status;
    private String cancellationReason;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Reservation(BigDecimal bookedPrice, ReservationStatus status) {
        LocalDateTime now = LocalDateTime.now();
        validateReservationData(bookedPrice, status, now, now);
        this.bookedPrice = bookedPrice;
        this.status = status;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Reservation(int id, BigDecimal bookedPrice, ReservationStatus status, String cancellationReason, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateReservationData(bookedPrice, status, createdAt, updatedAt);
        this.id = id;
        this.bookedPrice = bookedPrice;
        this.status = status;
        this.cancellationReason = cancellationReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private void validateReservationData(BigDecimal bookedPrice, ReservationStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (bookedPrice == null || bookedPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Booked price cannot be null or negative.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Reservation status cannot be null.");
        }
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated date cannot be before created date.");
        }
    }

    public int getId() {
        return id;
    }

    public BigDecimal getBookedPrice() {
        return bookedPrice;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void start() {
        if (this.status != ReservationStatus.PENDING) {
            throw new IllegalStateException("Reservation can only be started if it is in PENDING status.");
        }
        this.status = ReservationStatus.IN_PROGRESS;
        this.updatedAt = LocalDateTime.now();
    }

    public void complete() {
        if (this.status != ReservationStatus.IN_PROGRESS) {
            throw new IllegalStateException("Reservation can only be completed if it is in IN_PROGRESS status.");
        }
        this.status = ReservationStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel(String reason) {
        if (this.status == ReservationStatus.COMPLETED || this.status == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation cannot be cancelled if it is already COMPLETED or CANCELLED.");
        }
        this.status = ReservationStatus.CANCELLED;
        this.cancellationReason = reason;
        this.updatedAt = LocalDateTime.now();
    }

    public void reject(String reason) {
        if (this.status != ReservationStatus.PENDING) {
            throw new IllegalStateException("Reservation can only be rejected if it is in PENDING status.");
        }
        this.status = ReservationStatus.REJECTED;
        this.cancellationReason = reason;
        this.updatedAt = LocalDateTime.now();
    }

    public void confirm() {
        if (this.status != ReservationStatus.PENDING) {
            throw new IllegalStateException("Reservation can only be confirmed if it is in PENDING status.");
        }
        this.status = ReservationStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }
}
