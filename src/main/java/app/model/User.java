package app.model;

import app.enums.AccountStatus;
import app.enums.UserRole;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(unique = true)
    private  String username;
    private String fullName;
    private String email;
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;
    private  LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "owner")
    private List<Pet> pets = new ArrayList<>();
    @OneToMany(mappedBy = "sender")
    private List<Message> sentMessages = new ArrayList<>();
    @OneToMany(mappedBy = "receiver")
    private List<Message> receivedMessages = new ArrayList<>();
    @OneToMany(mappedBy = "customer")
    private List<Reservation> reservations = new ArrayList<>();
    @OneToMany(mappedBy = "caretaker")
    private List<Reservation> assignedReservations = new ArrayList<>();
    @ManyToMany(mappedBy = "performers")
    private List<Service> performedServices = new ArrayList<>();
    @OneToMany(mappedBy = "author")
    private List<Review> writtenReviews = new ArrayList<>();
    @OneToMany(mappedBy = "reviewedUser")
    private List<Review> receivedReviews = new ArrayList<>();
    @OneToMany(mappedBy = "author")
    private List<Comment> comments = new ArrayList<>();
    @OneToMany(mappedBy = "profileOwner")
    private List<Comment> profileComments = new ArrayList<>();
    @OneToOne(mappedBy = "manager")
    private Company managedCompany;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_company_id")
    private Company employerCompany;

    protected User() {
        this.username = null;
        this.createdAt = null;
    }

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

    public List<Message> getSentMessages() {
        return Collections.unmodifiableList(sentMessages);
    }

    public List<Message> getReceivedMessages() {
        return Collections.unmodifiableList(receivedMessages);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public List<Reservation> getAssignedReservations() {
        return Collections.unmodifiableList(assignedReservations);
    }

    public List<Service> getPerformedServices() {
        return Collections.unmodifiableList(performedServices);
    }

    public List<Review> getWrittenReviews() {
        return Collections.unmodifiableList(writtenReviews);
    }

    public List<Review> getReceivedReviews() {
        return Collections.unmodifiableList(receivedReviews);
    }

    public double getAverageRating() {
        return receivedReviews.stream()
                .filter(review -> Boolean.TRUE.equals(review.getIsActive()))
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }

    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    public List<Comment> getProfileComments() {
        return Collections.unmodifiableList(profileComments);
    }

    public Company getManagedCompany() {
        return managedCompany;
    }

    public Company getEmployerCompany() {
        return employerCompany;
    }

    void addPetReference(Pet pet) {
        if (!pets.contains(pet)) {
            pets.add(pet);
        }
    }

    void removePetReference(Pet pet) {
        pets.remove(pet);
    }

    void addSentMessageReference(Message message) {
        if (!sentMessages.contains(message)) {
            sentMessages.add(message);
        }
    }

    void addReceivedMessageReference(Message message) {
        if (!receivedMessages.contains(message)) {
            receivedMessages.add(message);
        }
    }

    void addReservationReference(Reservation reservation) {
        if (!reservations.contains(reservation)) {
            reservations.add(reservation);
        }
    }

    void removeReservationReference(Reservation reservation) {
        reservations.remove(reservation);
    }

    void addAssignedReservationReference(Reservation reservation) {
        if (!assignedReservations.contains(reservation)) {
            assignedReservations.add(reservation);
        }
    }

    void removeAssignedReservationReference(Reservation reservation) {
        assignedReservations.remove(reservation);
    }

    void addPerformedServiceReference(Service service) {
        if (!performedServices.contains(service)) {
            performedServices.add(service);
        }
    }

    void removePerformedServiceReference(Service service) {
        performedServices.remove(service);
    }

    void addWrittenReviewReference(Review review) {
        if (!writtenReviews.contains(review)) {
            writtenReviews.add(review);
        }
    }

    void removeWrittenReviewReference(Review review) {
        writtenReviews.remove(review);
    }

    void addReceivedReviewReference(Review review) {
        if (!receivedReviews.contains(review)) {
            receivedReviews.add(review);
        }
    }

    void removeReceivedReviewReference(Review review) {
        receivedReviews.remove(review);
    }

    void addCommentReference(Comment comment) {
        if (!comments.contains(comment)) {
            comments.add(comment);
        }
    }

    void addProfileCommentReference(Comment comment) {
        if (!profileComments.contains(comment)) {
            profileComments.add(comment);
        }
    }

    void removeProfileCommentReference(Comment comment) {
        profileComments.remove(comment);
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

    void setManagedCompanyReference(Company company) {
        this.managedCompany = company;
    }

    public void setManagedCompany(Company company) {
        if (this.managedCompany == company) {
            return;
        }

        if (this.managedCompany != null) {
            this.managedCompany.setManagerReference(null);
        }

        this.managedCompany = company;

        if (company != null) {
            company.setManagerReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void setEmployerCompany(Company company) {
        if (this.employerCompany == company) {
            return;
        }

        if (this.employerCompany != null) {
            this.employerCompany.removeEmployeeReference(this);
        }

        this.employerCompany = company;

        if (company != null) {
            company.addEmployeeReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void addPerformedService(Service service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }

        if (!performedServices.contains(service)) {
            performedServices.add(service);
            service.addPerformerReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void removePerformedService(Service service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }

        if (performedServices.remove(service)) {
            service.removePerformerReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }
}
