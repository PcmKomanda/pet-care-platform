package app.model;

import app.enums.PetSpecies;
import app.enums.ServiceStatus;
import app.enums.ServiceType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Service {
    private int id;
    private String name;
    private String description;
    private ServiceType type;
    private int durationMinutes;
    private List<PetSpecies> species = new ArrayList<>();
    private BigDecimal minPetWeight;
    private BigDecimal maxPetWeight;
    private ServiceStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Company company;
    private final List<User> performers = new ArrayList<>();
    private final List<ServiceTimeSlot> timeSlots = new ArrayList<>();

    public Service(String name, String description, ServiceType type, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status, Company company) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status, type);
        validateCompany(company);
        this.name = name;
        this.description = description;
        this.type = type;
        this.durationMinutes = durationMinutes;
        this.species = species;
        this.minPetWeight = minPetWeight;
        this.maxPetWeight = maxPetWeight;
        this.status = status;
        this.company = company;
        this.createdAt = now;
        this.updatedAt = now;
        company.addServiceReference(this);
    }

    public Service(int id, String name, String description, ServiceType type, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status, Company company, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status, type);
        validateCompany(company);
        validateTimestamps(createdAt, updatedAt);
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.durationMinutes = durationMinutes;
        this.species = species;
        this.minPetWeight = minPetWeight;
        this.maxPetWeight = maxPetWeight;
        this.status = status;
        this.company = company;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        company.addServiceReference(this);
    }

    private void validateServiceData(String name, int durationMinutes, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status, ServiceType type) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Service name cannot be empty.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Service type cannot be null.");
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

    private void validateCompany(Company company) {
        if (company == null) {
            throw new IllegalArgumentException("Company cannot be null.");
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

    public ServiceType getType() {
        return type;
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

    public Company getCompany() {
        return company;
    }

    public List<User> getPerformers() {
        return Collections.unmodifiableList(performers);
    }

    public List<ServiceTimeSlot> getTimeSlots() {
        return Collections.unmodifiableList(timeSlots);
    }

    public void updateDetails(String name, String description, ServiceType type, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status, type);
        validateTimestamps(this.createdAt, now);
        this.name = name;
        this.description = description;
        this.type = type;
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

        if (!timeSlots.contains(timeSlot)) {
            timeSlots.add(timeSlot);
            timeSlot.setServiceReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void removeTimeSlot(ServiceTimeSlot timeSlot) {
        if (timeSlot == null) {
            throw new IllegalArgumentException("Time slot cannot be null.");
        }

        if (!timeSlots.contains(timeSlot)) {
            return;
        }

        if (!timeSlot.getReservations().isEmpty()) {
            throw new IllegalStateException(
                    "A time slot with reservations cannot be removed."
            );
        }

        timeSlots.remove(timeSlot);
        timeSlot.setServiceReference(null);
        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        if (company == null) {
            return;
        }

        boolean hasReservationHistory = timeSlots.stream()
                .anyMatch(timeSlot -> !timeSlot.getReservations().isEmpty());

        if (hasReservationHistory) {
            throw new IllegalStateException(
                    "A service with reservation history cannot be deleted."
            );
        }

        for (User performer : performers) {
            performer.removePerformedServiceReference(this);
        }
        performers.clear();

        for (ServiceTimeSlot timeSlot : timeSlots) {
            timeSlot.setServiceReference(null);
        }
        timeSlots.clear();

        company.removeServiceReference(this);
        company = null;
    }

    public boolean checkAvailability(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Date and time cannot be null.");
        }

        return timeSlots.stream().anyMatch(slot ->
                slot.isAvailable()
                        && !slot.getStartDateTime().isAfter(dateTime)
                        && slot.getEndDateTime().isAfter(dateTime)
        );
    }

    void setCompanyReference(Company company) {
        this.company = company;
    }

    void addTimeSlotReference(ServiceTimeSlot timeSlot) {
        if (!timeSlots.contains(timeSlot)) {
            timeSlots.add(timeSlot);
        }
    }

    void addPerformerReference(User performer) {
        if (!performers.contains(performer)) {
            performers.add(performer);
        }
    }

    void removePerformerReference(User performer) {
        performers.remove(performer);
    }
}
