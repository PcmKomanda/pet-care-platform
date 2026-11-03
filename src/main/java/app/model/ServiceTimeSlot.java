package app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ServiceTimeSlot {
    private int id;
    private BigDecimal price;
    private int maxAnimals;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private boolean isAvailable;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ServiceTimeSlot(BigDecimal price, int maxAnimals, LocalDateTime startDateTime, LocalDateTime endDateTime, boolean isAvailable) {
        LocalDateTime now = LocalDateTime.now();
        validateTimeSlotData(price, maxAnimals, startDateTime, endDateTime);
        this.price = price;
        this.maxAnimals = maxAnimals;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.isAvailable = isAvailable;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public ServiceTimeSlot(int id, BigDecimal price, int maxAnimals, LocalDateTime startDateTime, LocalDateTime endDateTime, boolean isAvailable, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateTimeSlotData(price, maxAnimals, startDateTime, endDateTime);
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
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public void updateDetails(BigDecimal price, int maxAnimals, LocalDateTime startDateTime, LocalDateTime endDateTime, boolean isAvailable) {
        validateTimeSlotData(price, maxAnimals, startDateTime, endDateTime);
        this.price = price;
        this.maxAnimals = maxAnimals;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.isAvailable = isAvailable;
        this.updatedAt = LocalDateTime.now();
    }

    public void markAsUnavailable() {
        this.isAvailable = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void markAsAvailable() {
        this.isAvailable = true;
        this.updatedAt = LocalDateTime.now();
    }
}
