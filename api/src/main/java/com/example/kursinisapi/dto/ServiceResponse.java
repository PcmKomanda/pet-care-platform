package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.PetSpecies;
import com.example.kursinisapi.enums.ServiceLocation;
import com.example.kursinisapi.enums.ServiceStatus;
import com.example.kursinisapi.enums.ServiceType;
import com.example.kursinisapi.model.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ServiceResponse(
        int id,
        String name,
        String description,
        ServiceType type,
        ServiceLocation location,
        int durationMinutes,
        List<PetSpecies> species,
        BigDecimal minPetWeight,
        BigDecimal maxPetWeight,
        ServiceStatus status,
        CompanySummary company,
        List<UserResponse> performers,
        int timeSlotCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ServiceResponse from(Service service) {
        if (service == null) return null;

        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getType(),
                service.getLocation(),
                service.getDurationMinutes(),
                service.getSpecies() == null ? List.of() : List.copyOf(service.getSpecies()),
                service.getMinPetWeight(),
                service.getMaxPetWeight(),
                service.getStatus(),
                CompanySummary.from(service.getCompany()),
                service.getPerformers().stream()
                        .map(UserResponse::from)
                        .toList(),
                service.getTimeSlots().size(),
                service.getCreatedAt(),
                service.getUpdatedAt()
        );
    }

    public static List<ServiceResponse> from(List<Service> services) {
        if (services == null) return null;

        return services.stream()
                .map(ServiceResponse::from)
                .toList();
    }
}
