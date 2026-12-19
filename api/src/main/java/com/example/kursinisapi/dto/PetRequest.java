package com.example.kursinisapi.dto;

import com.example.kursinisapi.enums.PetSpecies;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PetRequest {
    private String name;
    private String description;
    private PetSpecies species;
    private String breed;
    private LocalDate birthDate;
    private BigDecimal weight;
}
