package app.model;

import app.enums.AccountStatus;
import app.enums.PetSpecies;
import app.enums.ReservationStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private BigDecimal bookedPrice;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;
    private String cancellationReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_time_slot_id", nullable = false)
    private ServiceTimeSlot serviceTimeSlot;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "caretaker_id")
    private User caretaker;
    @OneToOne(mappedBy = "reservation")
    private ServiceReport serviceReport;
    @OneToMany(mappedBy = "reservation")
    private List<Review> reviews = new ArrayList<>();
    @OneToMany(mappedBy = "reservation")
    private List<Message> messages = new ArrayList<>();

    protected Reservation() {
    }

    public Reservation(BigDecimal bookedPrice, ReservationStatus status, Pet pet, ServiceTimeSlot serviceTimeSlot, User customer, User caretaker) {
        LocalDateTime now = LocalDateTime.now();
        validateReservationData(bookedPrice, status, now, now);
        validateRequiredAssociations(pet, serviceTimeSlot, customer);
        validateCustomerNotBlocked(customer);
        validatePetMatchesService(pet, serviceTimeSlot);
        validateSlotHasFreePlaces(serviceTimeSlot);
        this.bookedPrice = bookedPrice;
        this.status = status;
        this.pet = pet;
        this.serviceTimeSlot = serviceTimeSlot;
        this.customer = customer;
        this.caretaker = caretaker;
        this.createdAt = now;
        this.updatedAt = now;
        wireAssociations(pet, serviceTimeSlot, customer, caretaker);
    }

    public Reservation(int id, BigDecimal bookedPrice, ReservationStatus status, String cancellationReason, LocalDateTime createdAt, LocalDateTime updatedAt, Pet pet, ServiceTimeSlot serviceTimeSlot, User customer, User caretaker) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateReservationData(bookedPrice, status, createdAt, updatedAt);
        validateRequiredAssociations(pet, serviceTimeSlot, customer);
        this.id = id;
        this.bookedPrice = bookedPrice;
        this.status = status;
        this.cancellationReason = cancellationReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.pet = pet;
        this.serviceTimeSlot = serviceTimeSlot;
        this.customer = customer;
        this.caretaker = caretaker;
        wireAssociations(pet, serviceTimeSlot, customer, caretaker);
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

    private void validateRequiredAssociations(Pet pet, ServiceTimeSlot serviceTimeSlot, User customer) {
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }
        if (serviceTimeSlot == null) {
            throw new IllegalArgumentException("Service time slot cannot be null.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
    }

    private void validateCustomerNotBlocked(User customer) {
        if (customer.getStatus() == AccountStatus.BLOCKED) {
            throw new IllegalStateException(
                    "A blocked user cannot create reservations."
            );
        }
    }

    private void validatePetMatchesService(Pet pet, ServiceTimeSlot serviceTimeSlot) {
        Service service = serviceTimeSlot.getService();
        if (service == null) {
            throw new IllegalArgumentException("Service time slot must belong to a service.");
        }

        List<PetSpecies> supportedSpecies = service.getSpecies();
        if (supportedSpecies == null || !supportedSpecies.contains(pet.getSpecies())) {
            throw new IllegalArgumentException(
                    "Pet species (" + pet.getSpecies() + ") is not supported by this service."
            );
        }

        BigDecimal weight = pet.getWeight();
        if (service.getMinPetWeight() != null && weight.compareTo(service.getMinPetWeight()) < 0) {
            throw new IllegalArgumentException(
                    "Pet is below the minimum weight required by this service."
            );
        }
        if (service.getMaxPetWeight() != null && weight.compareTo(service.getMaxPetWeight()) > 0) {
            throw new IllegalArgumentException(
                    "Pet exceeds the maximum weight allowed by this service."
            );
        }
    }

    private void validateSlotHasFreePlaces(ServiceTimeSlot serviceTimeSlot) {
        long occupyingReservations = serviceTimeSlot.getReservations().stream()
                .filter(reservation -> reservation.getStatus() != ReservationStatus.CANCELLED
                        && reservation.getStatus() != ReservationStatus.REJECTED)
                .count();

        if (occupyingReservations >= serviceTimeSlot.getMaxAnimals()) {
            throw new IllegalStateException(
                    "Selected time slot has no free places."
            );
        }
    }

    private void wireAssociations(Pet pet, ServiceTimeSlot serviceTimeSlot, User customer, User caretaker) {
        pet.addReservationReference(this);
        serviceTimeSlot.addReservationReference(this);
        customer.addReservationReference(this);
        if (caretaker != null) {
            caretaker.addAssignedReservationReference(this);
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

    public Pet getPet() {
        return pet;
    }

    public ServiceTimeSlot getServiceTimeSlot() {
        return serviceTimeSlot;
    }

    public User getCustomer() {
        return customer;
    }

    public User getCaretaker() {
        return caretaker;
    }

    public ServiceReport getServiceReport() {
        return serviceReport;
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    private void validateCanBeUpdated() {
        if (this.status != ReservationStatus.PENDING) {
            throw new IllegalStateException(
                    "Reservation details can only be updated while the reservation is PENDING."
            );
        }
    }

    public void setPet(Pet pet) {
        validateCanBeUpdated();
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }

        if (this.pet == pet) {
            return;
        }

        validatePetMatchesService(pet, this.serviceTimeSlot);

        this.pet.removeReservationReference(this);
        this.pet = pet;
        pet.addReservationReference(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void setServiceTimeSlot(ServiceTimeSlot serviceTimeSlot) {
        validateCanBeUpdated();
        if (serviceTimeSlot == null) {
            throw new IllegalArgumentException("Service time slot cannot be null.");
        }

        if (this.serviceTimeSlot == serviceTimeSlot) {
            return;
        }

        validatePetMatchesService(this.pet, serviceTimeSlot);
        validateSlotHasFreePlaces(serviceTimeSlot);

        this.serviceTimeSlot.removeReservationReference(this);
        this.serviceTimeSlot = serviceTimeSlot;
        serviceTimeSlot.addReservationReference(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void setCustomer(User customer) {
        validateCanBeUpdated();
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }

        if (this.customer == customer) {
            return;
        }

        validateCustomerNotBlocked(customer);

        this.customer.removeReservationReference(this);
        this.customer = customer;
        customer.addReservationReference(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void assignCaretaker(User caretaker) {
        validateCanBeUpdated();
        if (this.caretaker == caretaker) {
            return;
        }

        if (this.caretaker != null) {
            this.caretaker.removeAssignedReservationReference(this);
        }

        this.caretaker = caretaker;

        if (caretaker != null) {
            caretaker.addAssignedReservationReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void setServiceReport(ServiceReport serviceReport) {
        if (this.serviceReport == serviceReport) {
            return;
        }

        if (this.serviceReport != null) {
            this.serviceReport.setReservationReference(null);
        }

        setServiceReportReference(serviceReport);

        this.updatedAt = LocalDateTime.now();
    }

    public void addReview(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review cannot be null.");
        }

        addReviewReference(review);

        this.updatedAt = LocalDateTime.now();
    }

    public void addMessage(Message message) {
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null.");
        }

        addMessageReference(message);

        this.updatedAt = LocalDateTime.now();
    }

    public void start() {
        if (this.status != ReservationStatus.PENDING && this.status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Reservation can only be started if it is PENDING or CONFIRMED.");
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

    void setServiceReportReference(ServiceReport serviceReport) {
        this.serviceReport = serviceReport;

        if (serviceReport != null) {
            serviceReport.setReservationReference(this);
        }
    }

    void removeServiceReportReference(ServiceReport serviceReport) {
        if (this.serviceReport == serviceReport) {
            this.serviceReport = null;
        }
    }

    void addReviewReference(Review review) {
        if (!reviews.contains(review)) {
            reviews.add(review);
            review.setReservationReference(this);
        }
    }

    void addMessageReference(Message message) {
        if (!messages.contains(message)) {
            messages.add(message);
            message.setReservationReference(this);
        }
    }
}
