package com.example.kursinisapi.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewRequest {
    private Integer reservationId;
    private Integer reviewedUserId;
    private Integer reviewedCompanyId;
    private int rating;
    private String comment;
}
