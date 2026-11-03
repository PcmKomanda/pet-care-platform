package app.model;

import java.time.LocalDateTime;

public class Review {
    private int id;
    private int rating;
    private String comment;
    private Boolean isActive;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Review(int rating, String comment, Boolean isActive) {
        LocalDateTime now = LocalDateTime.now();
        validateReviewData(rating, comment);
        this.rating = rating;
        this.comment = comment;
        this.isActive = isActive;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Review(int id, int rating, String comment, Boolean isActive, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateReviewData(rating, comment);
        this.id = id;
        this.rating = rating;
        this.comment = comment;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private void validateReviewData(int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Comment cannot be empty.");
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

}
