package com.example.kursinisapi.model;

import com.example.kursinisapi.enums.ReservationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "service_time_slots")
public class ServiceTimeSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private BigDecimal price;
    private int maxAnimals;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private boolean isAvailable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;
    @OneToMany(mappedBy = "serviceTimeSlot")
    private List<Reservation> reservations = new ArrayList<>();

    protected ServiceTimeSlot() {
    }

    public ServiceTimeSlot(BigDecimal price, int maxAnimals, LocalDateTime startDateTime, LocalDateTime endDateTime, boolean isAvailable, Service service) {
        LocalDateTime now = LocalDateTime.now();
        validateTimeSlotData(price, maxAnimals, startDateTime, endDateTime);
        validateService(service);
        this.price = price;
        this.maxAnimals = maxAnimals;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.isAvailable = isAvailable;
        this.service = service;
        this.createdAt = now;
        this.updatedAt = now;
        service.addTimeSlotReference(this);
    }

    public ServiceTimeSlot(int id, BigDecimal price, int maxAnimals, LocalDateTime startDateTime, LocalDateTime endDateTime, boolean isAvailable, Service service, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateTimeSlotData(price, maxAnimals, startDateTime, endDateTime);
        validateService(service);
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated date cannot be before created date.");
        }
        this.id = id;
        this.price = price;
        this.maxAnimals = maxAnimals;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.isAvailable = isAvailable;
        this.service = service;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        service.addTimeSlotReference(this);
    }

    private void validateTimeSlotData(BigDecimal price, int maxAnimals, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be a non-negative value.");
        }
        if (maxAnimals <= 0) {
            throw new IllegalArgumentException("Max animals must be a positive integer.");
        }
        if (startDateTime == null || endDateTime == null) {
            throw new IllegalArgumentException("Start and end date/time cannot be null.");
        }
        if (endDateTime.isBefore(startDateTime)) {
            throw new IllegalArgumentException("End date/time cannot be before start date/time.");
        }
    }

    private void validateService(Service service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }
    }

    public int getId() {
        return id;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getMaxAnimals() {
        return maxAnimals;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Service getService() {
        return service;
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public void updateDetails(BigDecimal price, int maxAnimals, LocalDateTime startDateTime, LocalDateTime endDateTime, boolean isAvailable) {
        validateTimeSlotData(price, maxAnimals, startDateTime, endDateTime);
        validateMaxAnimals(maxAnimals);
        this.price = price;
        this.maxAnimals = maxAnimals;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.isAvailable = isAvailable;
        this.updatedAt = LocalDateTime.now();
    }

    private void validateMaxAnimals(int newMaxAnimals) {
        long occupyingReservations = reservations.stream()
                .filter(reservation -> reservation.getStatus() != ReservationStatus.CANCELLED
                        && reservation.getStatus() != ReservationStatus.REJECTED)
                .count();

        if (newMaxAnimals < occupyingReservations) {
            throw new IllegalArgumentException(
                    "Max animals cannot be reduced below the number of existing reservations ("
                            + occupyingReservations + ")."
            );
        }
    }

    public void markAsUnavailable() {
        this.isAvailable = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void markAsAvailable() {
        this.isAvailable = true;
        this.updatedAt = LocalDateTime.now();
    }

    void setServiceReference(Service service) {
        this.service = service;
    }

    void addReservationReference(Reservation reservation) {
        if (!reservations.contains(reservation)) {
            reservations.add(reservation);
        }
    }

    void removeReservationReference(Reservation reservation) {
        reservations.remove(reservation);
    }
}
