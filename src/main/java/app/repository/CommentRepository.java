package app.repository;

import app.util.JpaUtil;
import app.model.Comment;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CommentRepository extends JpaRepository<Comment> {

    public CommentRepository() {
        super(Comment.class);
    }

    /**
     * Loads all comments with their author and profile target fetched, so the
     * associations can be displayed after the EntityManager is closed.
     */
    public List<Comment> findAllWithDetails() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Comment c" +
                                    " JOIN FETCH c.author" +
                                    " LEFT JOIN FETCH c.company" +
                                    " LEFT JOIN FETCH c.profileOwner", Comment.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
