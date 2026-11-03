package app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ServiceReport {
    private int id;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private String activityDescription;
    private BigDecimal distanceWalked;
    private Boolean isPetFed;
    private String incidentReport;
    private String petBehaviorNotes;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ServiceReport(LocalDateTime actualStartTime, LocalDateTime actualEndTime, String activityDescription, BigDecimal distanceWalked, Boolean isPetFed, String incidentReport, String petBehaviorNotes) {
        LocalDateTime now = LocalDateTime.now();
        validateServiceReportData(actualStartTime, actualEndTime, now, now);
        this.actualStartTime = actualStartTime;
        this.actualEndTime = actualEndTime;
        this.activityDescription = activityDescription;
        this.distanceWalked = distanceWalked;
        this.isPetFed = isPetFed;
        this.incidentReport = incidentReport;
        this.petBehaviorNotes = petBehaviorNotes;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public ServiceReport(int id, LocalDateTime actualStartTime, LocalDateTime actualEndTime, String activityDescription, BigDecimal distanceWalked, Boolean isPetFed, String incidentReport, String petBehaviorNotes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateServiceReportData(actualStartTime, actualEndTime, createdAt, updatedAt);
        this.id = id;
        this.actualStartTime = actualStartTime;
        this.actualEndTime = actualEndTime;
        this.activityDescription = activityDescription;
        this.distanceWalked = distanceWalked;
        this.isPetFed = isPetFed;
        this.incidentReport = incidentReport;
        this.petBehaviorNotes = petBehaviorNotes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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
}
