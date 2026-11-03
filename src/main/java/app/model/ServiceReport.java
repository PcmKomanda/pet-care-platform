package app.model;

import app.enums.ReservationStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "service_reports")
public class ServiceReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private String activityDescription;
    private BigDecimal distanceWalked;
    private Boolean isPetFed;
    private String incidentReport;
    private String petBehaviorNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;
    @OneToMany(mappedBy = "serviceReport", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServicePhoto> photos = new ArrayList<>();

    protected ServiceReport() {
    }

    public ServiceReport(LocalDateTime actualStartTime, LocalDateTime actualEndTime, String activityDescription, BigDecimal distanceWalked, Boolean isPetFed, String incidentReport, String petBehaviorNotes, Reservation reservation) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceReportData(actualStartTime, actualEndTime, now, now);
        validateReservation(reservation);
        this.actualStartTime = actualStartTime;
        this.actualEndTime = actualEndTime;
        this.activityDescription = activityDescription;
        this.distanceWalked = distanceWalked;
        this.isPetFed = isPetFed;
        this.incidentReport = incidentReport;
        this.petBehaviorNotes = petBehaviorNotes;
        this.reservation = reservation;
        this.createdAt = now;
        this.updatedAt = now;
        reservation.setServiceReportReference(this);
    }

    public ServiceReport(int id, LocalDateTime actualStartTime, LocalDateTime actualEndTime, String activityDescription, BigDecimal distanceWalked, Boolean isPetFed, String incidentReport, String petBehaviorNotes, LocalDateTime createdAt, LocalDateTime updatedAt, Reservation reservation) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateServiceReportData(actualStartTime, actualEndTime, createdAt, updatedAt);
        validateReservation(reservation);
        this.id = id;
        this.actualStartTime = actualStartTime;
        this.actualEndTime = actualEndTime;
        this.activityDescription = activityDescription;
        this.distanceWalked = distanceWalked;
        this.isPetFed = isPetFed;
        this.incidentReport = incidentReport;
        this.petBehaviorNotes = petBehaviorNotes;
        this.reservation = reservation;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        reservation.setServiceReportReference(this);
    }

    private void validateServiceReportData(LocalDateTime actualStartTime, LocalDateTime actualEndTime, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (actualStartTime == null || actualEndTime == null) {
            throw new IllegalArgumentException("Actual start and end times cannot be null.");
        }
        if (actualEndTime.isBefore(actualStartTime)) {
            throw new IllegalArgumentException("Actual end time cannot be before actual start time.");
        }
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated date cannot be before created date.");
        }
    }

    private void validateReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null.");
        }
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getActualStartTime() {
        return actualStartTime;
    }

    public LocalDateTime getActualEndTime() {
        return actualEndTime;
    }

    public String getActivityDescription() {
        return activityDescription;
    }

    public BigDecimal getDistanceWalked() {
        return distanceWalked;
    }

    public Boolean getPetFed() {
        return isPetFed;
    }

    public String getIncidentReport() {
        return incidentReport;
    }

    public String getPetBehaviorNotes() {
        return petBehaviorNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public List<ServicePhoto> getPhotos() {
        return Collections.unmodifiableList(photos);
    }

    public void addPhoto(ServicePhoto photo) {
        if (photo == null) {
            throw new IllegalArgumentException("Photo cannot be null.");
        }

        addPhotoReference(photo);

        this.updatedAt = LocalDateTime.now();
    }

    public void startService() {
        if(actualStartTime != null) {
            throw new IllegalStateException("Service has already started.");
        }
        LocalDateTime now = LocalDateTime.now();

        this.actualStartTime = now;
        this.updatedAt = now;
    }

    public void endService() {
        if(actualStartTime == null) {
            throw new IllegalStateException("Service has not started yet.");
        }
        if(actualEndTime != null) {
            throw new IllegalStateException("Service has already ended.");
        }
        LocalDateTime now = LocalDateTime.now();

        this.actualEndTime = now;
        this.updatedAt = now;
    }

    public void addIncident(String incidentReport) {
        if(incidentReport == null || incidentReport.isBlank()) {
            throw new IllegalArgumentException("Incident report cannot be null or empty.");
        }
        this.incidentReport = incidentReport;
        this.updatedAt = LocalDateTime.now();
    }

    public void markPetFed() {
        this.isPetFed = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void addDistanceWalked(BigDecimal distance) {
        if(distance == null || distance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Distance walked cannot be null or negative.");
        }
        this.distanceWalked = distance;
        this.updatedAt = LocalDateTime.now();
    }

    public void addPetBehaviorNotes(String notes) {
        if(notes == null || notes.isBlank()) {
            throw new IllegalArgumentException("Pet behavior notes cannot be null or empty.");
        }
        this.petBehaviorNotes = notes;
        this.updatedAt = LocalDateTime.now();
    }

    public void addActivityDescription(String description) {
        if(description == null || description.isBlank()) {
            throw new IllegalArgumentException("Activity description cannot be null or empty.");
        }
        this.activityDescription = description;
        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        if (reservation == null) {
            return;
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new IllegalStateException(
                    "A service report of a completed reservation cannot be deleted."
            );
        }

        for (ServicePhoto photo : photos) {
            photo.setServiceReportReference(null);
        }
        photos.clear();

        reservation.removeServiceReportReference(this);
        reservation = null;
    }

    void setReservationReference(Reservation reservation) {
        this.reservation = reservation;
    }

    void addPhotoReference(ServicePhoto photo) {
        if (!photos.contains(photo)) {
            photos.add(photo);
        }
    }
}
