package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.DayOfWeek;
import com.example.kursinisapi.model.WorkHours;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record WorkHoursResponse(
        int id,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        CompanySummary company,
        List<BreakResponse> breaks,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static WorkHoursResponse from(WorkHours workHours) {
        if (workHours == null) return null;

        return new WorkHoursResponse(
                workHours.getId(),
                workHours.getDayOfWeek(),
                workHours.getStartTime(),
                workHours.getEndTime(),
                CompanySummary.from(workHours.getCompany()),
                BreakResponse.from(workHours.getBreaks()),
                workHours.getCreatedAt(),
                workHours.getUpdatedAt()
        );
    }

    public static List<WorkHoursResponse> from(List<WorkHours> workHours) {
        if (workHours == null) return null;

        return workHours.stream()
                .map(WorkHoursResponse::from)
                .toList();
    }
}
