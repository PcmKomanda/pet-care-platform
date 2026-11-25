package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.ServiceStatus;
import com.example.kursinisapi.enums.ServiceType;
import com.example.kursinisapi.model.Service;

public record ServiceSummary(
        int id,
        String name,
        ServiceType type,
        int durationMinutes,
        ServiceStatus status,
        CompanySummary company
) {
    public static ServiceSummary from(Service service) {
        if (service == null) return null;

        return new ServiceSummary(
                service.getId(),
                service.getName(),
                service.getType(),
                service.getDurationMinutes(),
                service.getStatus(),
                CompanySummary.from(service.getCompany())
        );
    }
}
