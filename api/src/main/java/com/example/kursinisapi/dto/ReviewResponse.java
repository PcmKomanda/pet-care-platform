package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.Review;

import java.time.LocalDateTime;
import java.util.List;

public record ReviewResponse(
        int id,
        int rating,
        String comment,
        Boolean isActive,
        UserResponse author,
        UserResponse reviewedUser,
        CompanySummary reviewedCompany,
        int reservationId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ReviewResponse from(Review review) {
        if (review == null) return null;

        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getIsActive(),
                UserResponse.from(review.getAuthor()),
                UserResponse.from(review.getReviewedUser()),
                CompanySummary.from(review.getReviewedCompany()),
                review.getReservation() == null ? 0 : review.getReservation().getId(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    public static List<ReviewResponse> from(List<Review> reviews) {
        if (reviews == null) return null;

        return reviews.stream()
                .map(ReviewResponse::from)
                .toList();
    }
}
