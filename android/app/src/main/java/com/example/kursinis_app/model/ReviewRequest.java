package com.example.kursinis_app.model;

public class ReviewRequest {

    private final Integer reservationId;
    private final Integer reviewedUserId;
    private final Integer reviewedCompanyId;
    private final int rating;
    private final String comment;

    public ReviewRequest(Integer reservationId, Integer reviewedUserId,
                         Integer reviewedCompanyId, int rating, String comment) {
        this.reservationId = reservationId;
        this.reviewedUserId = reviewedUserId;
        this.reviewedCompanyId = reviewedCompanyId;
        this.rating = rating;
        this.comment = comment;
    }
}
