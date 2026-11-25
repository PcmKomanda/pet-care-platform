package com.example.kursinisapi.model;

import com.example.kursinisapi.enums.PetSpecies;
import com.example.kursinisapi.enums.UserRole;
import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "pets")
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PetSpecies species;
    private String breed;
    private LocalDate birthDate;
    private BigDecimal weight;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "pet")
    private List<Reservation> reservations = new ArrayList<>();

    protected Pet() {
    }

    public Pet(String name, String description, PetSpecies species, String breed, LocalDate birthDate, BigDecimal weight, User owner) {
        LocalDateTime now = LocalDateTime.now();

        validatePetData(name, description, species, breed, birthDate, weight, now, now);
        validateOwner(owner);
        this.name = name;
        this.description = description;
        this.species = species;
        this.breed = breed;
        this.birthDate = birthDate;
        this.weight = weight;
        this.owner = owner;
        this.createdAt = now;
        this.updatedAt = this.createdAt;

        if (owner != null) {
            owner.addPetReference(this);
        }
    }

    public Pet(int id, String name, String description, PetSpecies species, String breed, LocalDate birthDate, BigDecimal weight, LocalDateTime createdAt, LocalDateTime updatedAt, User owner) {
        if(id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validatePetData(name, description, species, breed, birthDate, weight, createdAt, updatedAt);
        this.id = id;
        this.name = name;
        this.description = description;
        this.species = species;
        this.breed = breed;
        this.birthDate = birthDate;
        this.weight = weight;
        this.owner = owner;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;

        if (owner != null) {
            owner.addPetReference(this);
        }
    }

    private static void validatePetData(String name, String description, PetSpecies species, String breed, LocalDate birthDate, BigDecimal weight, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if(species == null) {
            throw new IllegalArgumentException("Species cannot be null.");
        }
        if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Birth date cannot be null or in the future."
            );
        }
        if(weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight must be a positive number.");
        }
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "Updated timestamp cannot be before creation timestamp."
            );
        }
    }
    private static void validateOwner(User owner) {
        if (owner != null && owner.getRole() != UserRole.PET_OWNER) {
            throw new IllegalArgumentException(
                    "Owner must have the PET_OWNER role."
            );
        }
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public void updateDetails(String name, String description, PetSpecies species, String breed, LocalDate birthDate, BigDecimal weight) {
        LocalDateTime now = LocalDateTime.now();
        validatePetData(name, description, species, breed, birthDate, weight, createdAt, now);
        this.name = name;
        this.description = description;
        this.species = species;
        this.breed = breed;
        this.birthDate = birthDate;
        this.weight = weight;
        this.updatedAt = now;
    }

    public void changeOwner(User newOwner) {
        validateOwner(newOwner);

        if (this.owner == newOwner) {
            return;
        }

        User previousOwner = this.owner;

        this.owner = newOwner;
        this.updatedAt = LocalDateTime.now();

        if (previousOwner != null) {
            previousOwner.removePetReference(this);
        }

        if (newOwner != null) {
            newOwner.addPetReference(this);
        }
    }

    public int calculateAge() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    void addReservationReference(Reservation reservation) {
        if (!reservations.contains(reservation)) {
            reservations.add(reservation);
        }
    }

    void removeReservationReference(Reservation reservation) {
        reservations.remove(reservation);
    }
}
