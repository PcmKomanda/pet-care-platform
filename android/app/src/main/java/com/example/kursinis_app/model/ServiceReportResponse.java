package com.example.kursinis_app.model;

public class ServiceReportResponse {

    private int id;
    private String activityDescription;
    private Double distanceWalked;
    private Boolean isPetFed;
    private String incidentReport;
    private String petBehaviorNotes;

    public int getId() {
        return id;
    }

    public String getActivityDescription() {
        return activityDescription;
    }

    public Double getDistanceWalked() {
        return distanceWalked;
    }

    public Boolean isPetFed() {
        return isPetFed;
    }

    public String getIncidentReport() {
        return incidentReport;
    }

    public String getPetBehaviorNotes() {
        return petBehaviorNotes;
    }
}
