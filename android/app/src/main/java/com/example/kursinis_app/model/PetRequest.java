package com.example.kursinis_app.model;

public class PetRequest {

    private final String name;
    private final String description;
    private final String species;
    private final String breed;
    private final String birthDate;
    private final double weight;

    public PetRequest(String name, String description, String species, String breed,
                      String birthDate, double weight) {
        this.name = name;
        this.description = description;
        this.species = species;
        this.breed = breed;
        this.birthDate = birthDate;
        this.weight = weight;
    }
}
