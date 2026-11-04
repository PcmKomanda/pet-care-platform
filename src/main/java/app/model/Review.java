package app.model;

import app.enums.ReservationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int rating;
    @Column(nullable = false)
    private String comment;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_user_id")
    private User reviewedUser;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_company_id")
    private Company reviewedCompany;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    protected Review() {
    }

    public Review(int rating, String comment, Boolean isActive, User author, Reservation reservation, User reviewedUser, Company reviewedCompany) {
        LocalDateTime now = LocalDateTime.now();
        validateReviewData(rating, comment);
        validateAssociations(author, reservation);
        validateSingleReviewTarget(reviewedUser, reviewedCompany);
        validateReservationCompleted(reservation);
        validateSingleReviewPerParticipant(author, reservation);
        this.rating = rating;
        this.comment = comment;
        this.isActive = isActive;
        this.author = author;
        this.reservation = reservation;
        this.reviewedUser = reviewedUser;
        this.reviewedCompany = reviewedCompany;
        this.createdAt = now;
        this.updatedAt = now;
        wireAssociations(author, reservation, reviewedUser, reviewedCompany);
    }

    public Review(int id, int rating, String comment, Boolean isActive, User author, Reservation reservation, User reviewedUser, Company reviewedCompany, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateReviewData(rating, comment);
        validateAssociations(author, reservation);
        validateSingleReviewTarget(reviewedUser, reviewedCompany);
        this.id = id;
        this.rating = rating;
        this.comment = comment;
        this.isActive = isActive;
        this.author = author;
        this.reservation = reservation;
        this.reviewedUser = reviewedUser;
        this.reviewedCompany = reviewedCompany;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        wireAssociations(author, reservation, reviewedUser, reviewedCompany);
    }

    private void validateReviewData(int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty.");
        }
    }

    private void validateAssociations(User author, Reservation reservation) {
        if (author == null) {
            throw new IllegalArgumentException("Author cannot be null.");
        }
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null.");
        }
    }

    private void validateSingleReviewTarget(User reviewedUser, Company reviewedCompany) {
        if ((reviewedUser == null) == (reviewedCompany == null)) {
            throw new IllegalArgumentException(
                    "A review must target either a user or a company, but not both."
            );
        }
    }

    private void validateReservationCompleted(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new IllegalStateException(
                    "A review can only be submitted for a completed reservation."
            );
        }
    }

    private void validateSingleReviewPerParticipant(User author, Reservation reservation) {
        boolean alreadyReviewed = reservation.getReviews().stream()
                .anyMatch(review -> review.getAuthor() == author);

        if (alreadyReviewed) {
            throw new IllegalStateException(
                    "A participant can submit only one review per reservation."
            );
        }
    }

    private void wireAssociations(User author, Reservation reservation, User reviewedUser, Company reviewedCompany) {
        author.addWrittenReviewReference(this);
        reservation.addReviewReference(this);
        if (reviewedUser != null) {
            reviewedUser.addReceivedReviewReference(this);
        }
        if (reviewedCompany != null) {
            reviewedCompany.addReviewReference(this);
        }
    }

    public int getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public User getAuthor() {
        return author;
    }

    public User getReviewedUser() {
        return reviewedUser;
    }

    public Company getReviewedCompany() {
        return reviewedCompany;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReviewedUser(User reviewedUser) {
        if (this.reviewedUser == reviewedUser) {
            return;
        }

        validateSingleReviewTarget(reviewedUser, this.reviewedCompany);

        if (this.reviewedUser != null) {
            this.reviewedUser.removeReceivedReviewReference(this);
        }

        this.reviewedUser = reviewedUser;

        if (reviewedUser != null) {
            reviewedUser.addReceivedReviewReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void setReviewedCompany(Company reviewedCompany) {
        if (this.reviewedCompany == reviewedCompany) {
            return;
        }

        validateSingleReviewTarget(this.reviewedUser, reviewedCompany);

        if (this.reviewedCompany != null) {
            this.reviewedCompany.removeReviewReference(this);
        }

        this.reviewedCompany = reviewedCompany;

        if (reviewedCompany != null) {
            reviewedCompany.addReviewReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void updateReview(int rating, String comment) {
        validateReviewData(rating, comment);
        this.rating = rating;
        this.comment = comment;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.isActive = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void activate() {
        this.isActive = true;
        this.updatedAt = LocalDateTime.now();
    }

    void setReservationReference(Reservation reservation) {
        this.reservation = reservation;
    }

}
