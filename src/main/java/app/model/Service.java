package app.model;

import app.enums.PetSpecies;
import app.enums.ServiceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Service {
    private int id;
    private String name;
    private String description;
    private int durationMinutes;
    private List<PetSpecies> species = new ArrayList<>();
    private BigDecimal minPetWeight;
    private BigDecimal maxPetWeight;
    private ServiceStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Service(String name, String description, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status);
        this.name = name;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.species = species;
        this.minPetWeight = minPetWeight;
        this.maxPetWeight = maxPetWeight;
        this.status = status;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Service(int id, String name, String description, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status);
        validateTimestamps(createdAt, updatedAt);
        this.id = id;
        this.name = name;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.species = species;
        this.minPetWeight = minPetWeight;
        this.maxPetWeight = maxPetWeight;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private void validateServiceData(String name, int durationMinutes, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Service name cannot be empty.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be a positive integer.");
        }
        if (minPetWeight.compareTo(maxPetWeight) > 0) {
            throw new IllegalArgumentException("Minimum pet weight cannot be greater than maximum pet weight.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }
    }

    private void validateTimestamps(LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated timestamp cannot be before creation timestamp.");
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public List<PetSpecies> getSpecies() {
        return species;
    }

    public BigDecimal getMinPetWeight() {
        return minPetWeight;
    }

    public BigDecimal getMaxPetWeight() {
        return maxPetWeight;
    }

    public ServiceStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void updateDetails(String name, String description, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status);
        validateTimestamps(this.createdAt, now);
        this.name = name;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.species = species;
        this.minPetWeight = minPetWeight;
        this.maxPetWeight = maxPetWeight;
        this.status = status;
        this.updatedAt = now;
    }

    public void changeStatus(ServiceStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("New status cannot be null.");
        }
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public void addTimeSlot(ServiceTimeSlot timeSlot) {
        if (timeSlot == null) {
            throw new IllegalArgumentException("Time slot cannot be null.");
        }

        // For example: this.timeSlots.add(timeSlot);
        this.updatedAt = LocalDateTime.now();
    }

    public void removeTimeSlot(ServiceTimeSlot timeSlot) {
        if (timeSlot == null) {
            throw new IllegalArgumentException("Time slot cannot be null.");
        }

        // For example: this.timeSlots.remove(timeSlot);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean checkAvailability(ServiceTimeSlot timeSlot) {
        if (timeSlot == null) {
            throw new IllegalArgumentException("Time slot cannot be null.");
        }

        // For example: return this.timeSlots.contains(timeSlot);
        return false; // Placeholder
    }
}
