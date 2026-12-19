package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.PetSpecies;
import com.example.kursinisapi.model.Pet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PetResponse(
        int id,
        String name,
        String description,
        PetSpecies species,
        String breed,
        LocalDate birthDate,
        int age,
        BigDecimal weight,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        UserResponse owner
) {
    public static PetResponse from(Pet pet) {
        if (pet == null) return null;

        return new PetResponse(
                pet.getId(),
                pet.getName(),
                pet.getDescription(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getBirthDate(),
                pet.calculateAge(),
                pet.getWeight(),
                pet.getCreatedAt(),
                pet.getUpdatedAt(),
                UserResponse.from(pet.getOwner())
        );
    }

    public static List<PetResponse> from(List<Pet> pets) {
        if (pets == null) return null;

        return pets.stream()
                .map(PetResponse::from)
                .toList();
    }
}
