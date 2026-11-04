package app.model;

import app.enums.PetSpecies;
import app.enums.ServiceLocation;
import app.enums.ServiceStatus;
import app.enums.ServiceType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "services")
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType type;
    @Enumerated(EnumType.STRING)
    @Column(name = "location")
    private ServiceLocation location;
    private int durationMinutes;
    @ElementCollection(targetClass = PetSpecies.class)
    @CollectionTable(name = "service_species", joinColumns = @JoinColumn(name = "service_id"))
    @Column(name = "species", nullable = false)
    @Enumerated(EnumType.STRING)
    private List<PetSpecies> species = new ArrayList<>();
    private BigDecimal minPetWeight;
    private BigDecimal maxPetWeight;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    @ManyToMany
    @JoinTable(name = "service_performers",
            joinColumns = @JoinColumn(name = "service_id"),
            inverseJoinColumns = @JoinColumn(name = "performer_id"))
    private List<User> performers = new ArrayList<>();
    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServiceTimeSlot> timeSlots = new ArrayList<>();

    protected Service() {
    }

    public Service(String name, String description, ServiceType type, ServiceLocation location, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status, Company company) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status, type, location);
        validateCompany(company);
        this.name = name;
        this.description = description;
        this.type = type;
        this.location = location;
        this.durationMinutes = durationMinutes;
        this.species = species != null ? new ArrayList<>(species) : new ArrayList<>();
        this.minPetWeight = minPetWeight;
        this.maxPetWeight = maxPetWeight;
        this.status = status;
        this.company = company;
        this.createdAt = now;
        this.updatedAt = now;
        company.addServiceReference(this);
    }

    public Service(int id, String name, String description, ServiceType type, ServiceLocation location, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status, Company company, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status, type, location);
        validateCompany(company);
        validateTimestamps(createdAt, updatedAt);
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.location = location;
        this.durationMinutes = durationMinutes;
        this.species = species != null ? new ArrayList<>(species) : new ArrayList<>();
        this.minPetWeight = minPetWeight;
        this.maxPetWeight = maxPetWeight;
        this.status = status;
        this.company = company;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        company.addServiceReference(this);
    }

    private void validateServiceData(String name, int durationMinutes, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status, ServiceType type, ServiceLocation location) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Service name cannot be empty.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Service type cannot be null.");
        }
        if (location == null) {
            throw new IllegalArgumentException("Service location cannot be null.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be a positive integer.");
        }
        if (minPetWeight != null && maxPetWeight != null
                && minPetWeight.compareTo(maxPetWeight) > 0) {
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

    public ServiceLocation getLocation() {
        // Legacy rows created before the location column existed default
        // to services performed at the company.
        return location == null ? ServiceLocation.AT_COMPANY : location;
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

    public void updateDetails(String name, String description, ServiceType type, ServiceLocation location, int durationMinutes, List<PetSpecies> species, BigDecimal minPetWeight, BigDecimal maxPetWeight, ServiceStatus status) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceData(name, durationMinutes, minPetWeight, maxPetWeight, status, type, location);
        validateTimestamps(this.createdAt, now);
        this.name = name;
        this.description = description;
        this.type = type;
        this.location = location;
        this.durationMinutes = durationMinutes;
        this.species = species != null ? new ArrayList<>(species) : new ArrayList<>();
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
