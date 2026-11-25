package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.ServiceReport;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ServiceReportResponse(
        int id,
        LocalDateTime actualStartTime,
        LocalDateTime actualEndTime,
        String activityDescription,
        BigDecimal distanceWalked,
        Boolean isPetFed,
        String incidentReport,
        String petBehaviorNotes,
        int reservationId,
        List<ServicePhotoResponse> photos,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ServiceReportResponse from(ServiceReport report) {
        if (report == null) return null;

        return new ServiceReportResponse(
                report.getId(),
                report.getActualStartTime(),
                report.getActualEndTime(),
                report.getActivityDescription(),
                report.getDistanceWalked(),
                report.getIsPetFed(),
                report.getIncidentReport(),
                report.getPetBehaviorNotes(),
                report.getReservation() == null ? 0 : report.getReservation().getId(),
                report.getPhotos().stream()
                        .map(ServicePhotoResponse::from)
                        .toList(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }

    public static List<ServiceReportResponse> from(List<ServiceReport> reports) {
        if (reports == null) return null;

        return reports.stream()
                .map(ServiceReportResponse::from)
                .toList();
    }
}
