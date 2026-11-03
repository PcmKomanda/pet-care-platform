package app.repository;

import app.util.JpaUtil;
import app.model.Review;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ReviewRepository extends JpaRepository<Review> {

    public ReviewRepository() {
        super(Review.class);
    }

    /**
     * Loads all reviews with their author, review target and reservation fetched,
     * so the associations can be displayed after the EntityManager is closed.
     */
    public List<Review> findAllWithDetails() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r" +
                                    " JOIN FETCH r.author" +
                                    " LEFT JOIN FETCH r.reviewedUser" +
                                    " LEFT JOIN FETCH r.reviewedCompany" +
                                    " JOIN FETCH r.reservation", Review.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
