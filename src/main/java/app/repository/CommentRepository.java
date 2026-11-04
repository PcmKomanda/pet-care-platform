package app.repository;

import app.model.Comment;
import app.model.Company;
import app.model.User;

import java.util.List;

public class CommentRepository extends JpaRepository<Comment> {

    public CommentRepository() {
        super(Comment.class);
    }

    public List<Comment> findAllWithDetails() {
        return many("SELECT c FROM Comment c"
                + " JOIN FETCH c.author"
                + " LEFT JOIN FETCH c.company"
                + " LEFT JOIN FETCH c.profileOwner");
    }

    public List<Comment> findByCompanyWithDetails(Company company) {
        return many("SELECT c FROM Comment c"
                        + " JOIN FETCH c.author"
                        + " LEFT JOIN FETCH c.parentComment"
                        + " WHERE c.company = :company"
                        + " ORDER BY c.createdAt",
                "company", company);
    }

    public List<Comment> findByProfileOwnerWithDetails(User profileOwner) {
        return many("SELECT c FROM Comment c"
                        + " JOIN FETCH c.author"
                        + " LEFT JOIN FETCH c.parentComment"
                        + " WHERE c.profileOwner = :profileOwner"
                        + " ORDER BY c.createdAt",
                "profileOwner", profileOwner);
    }

    public Comment findByIdWithReplies(int id) {
        return single("SELECT c FROM Comment c"
                + " LEFT JOIN FETCH c.replies"
                + " WHERE c.id = :id", "id", id);
    }
}
