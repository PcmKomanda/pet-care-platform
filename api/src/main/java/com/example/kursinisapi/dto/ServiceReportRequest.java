package com.example.kursinisapi.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class ServiceReportRequest {
    private Integer reservationId;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private String activityDescription;
    private BigDecimal distanceWalked;
    private Boolean isPetFed;
    private String incidentReport;
    private String petBehaviorNotes;
}
