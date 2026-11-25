package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.Comment;

import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(
        int id,
        String content,
        Boolean isDeleted,
        UserResponse author,
        CompanySummary company,
        UserResponse profileOwner,
        Integer parentCommentId,
        int replyCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CommentResponse from(Comment comment) {
        if (comment == null) return null;

        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getIsDeleted(),
                UserResponse.from(comment.getAuthor()),
                CompanySummary.from(comment.getCompany()),
                UserResponse.from(comment.getProfileOwner()),
                comment.getParentComment() == null ? null : comment.getParentComment().getId(),
                comment.getReplies().size(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }

    public static List<CommentResponse> from(List<Comment> comments) {
        if (comments == null) return null;

        return comments.stream()
                .map(CommentResponse::from)
                .toList();
    }
}
