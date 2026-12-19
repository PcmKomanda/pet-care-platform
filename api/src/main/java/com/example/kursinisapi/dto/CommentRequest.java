package com.example.kursinisapi.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentRequest {
    private String content;
    private Integer companyId;
    private Integer profileOwnerId;
    private Integer parentCommentId;
}
