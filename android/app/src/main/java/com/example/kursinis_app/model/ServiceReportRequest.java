package com.example.kursinis_app.model;

public class ServiceReportRequest {

    private final Integer reservationId;
    private final String actualStartTime;
    private final String actualEndTime;
    private final String activityDescription;
    private final Double distanceWalked;
    private final Boolean isPetFed;
    private final String incidentReport;
    private final String petBehaviorNotes;

    public ServiceReportRequest(Integer reservationId, String actualStartTime, String actualEndTime,
                                String activityDescription, Double distanceWalked, Boolean isPetFed,
                                String incidentReport, String petBehaviorNotes) {
        this.reservationId = reservationId;
        this.actualStartTime = actualStartTime;
        this.actualEndTime = actualEndTime;
        this.activityDescription = activityDescription;
        this.distanceWalked = distanceWalked;
        this.isPetFed = isPetFed;
        this.incidentReport = incidentReport;
        this.petBehaviorNotes = petBehaviorNotes;
    }
}
