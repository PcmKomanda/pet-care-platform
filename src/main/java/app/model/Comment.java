package app.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "comments")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String content;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private Comment parentComment;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_owner_id")
    private User profileOwner;
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "parentComment")
    private List<Comment> replies = new ArrayList<>();

    protected Comment() {
    }

    public Comment(String content, User author, Comment parentComment, Company company, User profileOwner) {
        validateCommentData(content, author);
        validateSingleProfileTarget(company, profileOwner);
        this.content = content;
        this.parentComment = parentComment;
        this.company = company;
        this.profileOwner = profileOwner;
        this.author = author;
        this.isDeleted = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        wireReferences(parentComment, author, company, profileOwner);
    }

    public Comment(int id, String content, Comment parentComment, User author, Company company, User profileOwner, Boolean isDeleted, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateCommentData(content, author);
        validateSingleProfileTarget(company, profileOwner);
        this.id = id;
        this.content = content;
        this.parentComment = parentComment;
        this.company = company;
        this.profileOwner = profileOwner;
        this.author = author;
        this.isDeleted = isDeleted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        wireReferences(parentComment, author, company, profileOwner);
    }

    private void validateCommentData(String content, User author) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Comment content cannot be empty.");
        }
        if (author == null) {
            throw new IllegalArgumentException("Author cannot be null.");
        }
    }

    private void validateSingleProfileTarget(Company company, User profileOwner) {
        if ((company == null) == (profileOwner == null)) {
            throw new IllegalArgumentException(
                    "A comment must target either a user profile or a company profile, but not both."
            );
        }
    }

    private void wireReferences(Comment parentComment, User author, Company company, User profileOwner) {
        author.addCommentReference(this);
        if (company != null) {
            company.addProfileCommentReference(this);
        }
        if (profileOwner != null) {
            profileOwner.addProfileCommentReference(this);
        }
        if (parentComment != null) {
            parentComment.addReplyReference(this);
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

    public User getProfileOwner() {
        return profileOwner;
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

    public List<Comment> getReplies() {
        return Collections.unmodifiableList(replies);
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

    void addReplyReference(Comment reply) {
        if (!replies.contains(reply)) {
            replies.add(reply);
        }
    }
}
