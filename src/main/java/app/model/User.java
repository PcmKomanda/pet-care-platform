package app.model;

import app.enums.AccountStatus;
import app.enums.UserRole;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User {
    private int id;
    private final String username;
    private String fullName;
    private String email;
    private String passwordHash;
    private UserRole role;
    private AccountStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private final List<Pet> pets = new ArrayList<>();
    private final List<Message> messages = new ArrayList<>();



    public User(String username, String fullName, String email, String passwordHash, UserRole role) {
        validateUserData(username, fullName, email, passwordHash, role);
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public User(int id, String username, String fullName, String email, String passwordHash, UserRole role, AccountStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if(id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateUserData(username, fullName, email, passwordHash, role);
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "Updated timestamp cannot be before creation timestamp."
            );
        }
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private static void validateUserData(String username, String fullName, String email, String passwordHash, UserRole role) {
        if(username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if(fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if(email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if(passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if(role == null) {
            throw new IllegalArgumentException("Role cannot be null.");
        }

    }

    public int getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getFullName() {
        return fullName;
    }
    public String getEmail() {
        return email;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public UserRole getRole() {
        return role;
    }
    public AccountStatus getStatus() {
        return status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    public List<Pet> getPets() {
        return Collections.unmodifiableList(pets);
    }

    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    void addPetReference(Pet pet) {
        if (!pets.contains(pet)) {
            pets.add(pet);
        }
    }

    void removePetReference(Pet pet) {
        pets.remove(pet);
    }

    public void updateProfile(String fullName, String email) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }

        this.fullName = fullName;
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }

    public void changePassword(String newPasswordHash) {
        if(newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        this.passwordHash = newPasswordHash;
        this.updatedAt = LocalDateTime.now();
    }

    public void blockAccount() {
        if (status == AccountStatus.BLOCKED) return;

        this.status = AccountStatus.BLOCKED;
        this.updatedAt = LocalDateTime.now();
    }

    public void unblockAccount() {
        if (status == AccountStatus.ACTIVE) return;

        this.status = AccountStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }

    public void changeRole(UserRole newRole) {
        if (newRole == null) {
            throw new IllegalArgumentException("Role cannot be null.");
        }
        this.role = newRole;
        this.updatedAt = LocalDateTime.now();
    }

    public void addPet(Pet pet) {
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }

        if (this.role != UserRole.PET_OWNER) {
            throw new IllegalStateException(
                    "Only users with the PET_OWNER role can have pets."
            );
        }

        pet.changeOwner(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void removePet(Pet pet) {
        if (pet == null) {
            throw new IllegalArgumentException("Pet cannot be null.");
        }

        if (pet.getOwner() == this) {
            pet.changeOwner(null);
            this.updatedAt = LocalDateTime.now();
        }
    }
}
