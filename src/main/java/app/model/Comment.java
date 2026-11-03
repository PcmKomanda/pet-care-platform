package app.model;

import java.time.LocalDateTime;

public class Comment {
    private int id;
    private String content;
    private final Comment parentComment;
    private final User author;
    private final Company company;
    private Boolean isDeleted;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Comment(String content, User author, Comment parentComment, Company company) {
        validateCommentData(content, author);
        this.content = content;
        this.parentComment = parentComment;
        this.company = company;
        this.author = author;
        this.isDeleted = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Comment(int id, String content, Comment parentComment, User author, Company company, Boolean isDeleted, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateCommentData(content, author);
        this.id = id;
        this.content = content;
        this.parentComment = parentComment;
        this.company = company;
        this.author = author;
        this.isDeleted = isDeleted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private void validateCommentData(String content, User author) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Comment content cannot be empty.");
        }
        if (author == null) {
            throw new IllegalArgumentException("Author cannot be null.");
        }
        if (company == null) {
            throw new IllegalArgumentException("Company cannot be null.");
        }
    }

    public int getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public Comment getParentComment() {
        return parentComment;
    }

    public User getAuthor() {
        return author;
    }

    public Company getCompany() {
        return company;
    }

    public Boolean isDeleted() {
        return isDeleted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void editContent(String newContent) {
        if (newContent == null || newContent.isBlank()) {
            throw new IllegalArgumentException("Comment content cannot be empty.");
        }
        this.content = newContent;
        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.isDeleted = true;
        this.updatedAt = LocalDateTime.now();
    }
}
