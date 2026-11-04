package app.repository;

import app.util.JpaUtil;
import app.model.Comment;
import app.model.Company;
import app.model.User;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CommentRepository extends JpaRepository<Comment> {

    public CommentRepository() {
        super(Comment.class);
    }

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

    public List<Comment> findByCompanyWithDetails(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Comment c" +
                                    " JOIN FETCH c.author" +
                                    " LEFT JOIN FETCH c.parentComment" +
                                    " WHERE c.company = :company" +
                                    " ORDER BY c.createdAt", Comment.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Comment> findByProfileOwnerWithDetails(User profileOwner) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Comment c" +
                                    " JOIN FETCH c.author" +
                                    " LEFT JOIN FETCH c.parentComment" +
                                    " WHERE c.profileOwner = :profileOwner" +
                                    " ORDER BY c.createdAt", Comment.class)
                    .setParameter("profileOwner", profileOwner)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Comment findByIdWithReplies(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Comment c" +
                                    " LEFT JOIN FETCH c.replies" +
                                    " WHERE c.id = :id", Comment.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
