package com.example.kursinis_app.model;

public class ReviewResponse {

    private int id;
    private int rating;
    private String comment;
    private UserResponse reviewedUser;
    private CompanySummary reviewedCompany;
    private int reservationId;

    public int getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public UserResponse getReviewedUser() {
        return reviewedUser;
    }

    public CompanySummary getReviewedCompany() {
        return reviewedCompany;
    }

    public int getReservationId() {
        return reservationId;
    }
}
