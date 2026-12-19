package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.VacationPeriod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record VacationPeriodResponse(
        int id,
        LocalDate startDate,
        LocalDate endDate,
        CompanySummary company,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static VacationPeriodResponse from(VacationPeriod vacationPeriod) {
        if (vacationPeriod == null) return null;

        return new VacationPeriodResponse(
                vacationPeriod.getId(),
                vacationPeriod.getStartDate(),
                vacationPeriod.getEndDate(),
                CompanySummary.from(vacationPeriod.getCompany()),
                vacationPeriod.getCreatedAt(),
                vacationPeriod.getUpdatedAt()
        );
    }

    public static List<VacationPeriodResponse> from(List<VacationPeriod> vacationPeriods) {
        if (vacationPeriods == null) return null;

        return vacationPeriods.stream()
                .map(VacationPeriodResponse::from)
                .toList();
    }
}
