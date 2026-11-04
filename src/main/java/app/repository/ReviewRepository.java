package app.repository;

import app.util.JpaUtil;
import app.model.Company;
import app.model.Review;
import app.model.User;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ReviewRepository extends JpaRepository<Review> {

    public ReviewRepository() {
        super(Review.class);
    }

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

    public List<Review> findByAuthorWithDetails(User author) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r" +
                                    " LEFT JOIN FETCH r.reviewedUser" +
                                    " LEFT JOIN FETCH r.reviewedCompany" +
                                    " JOIN FETCH r.reservation res" +
                                    " JOIN FETCH res.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service" +
                                    " WHERE r.author = :author" +
                                    " ORDER BY r.createdAt DESC", Review.class)
                    .setParameter("author", author)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Review> findByCompanyWithDetails(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Review r" +
                                    " JOIN FETCH r.author" +
                                    " LEFT JOIN FETCH r.reviewedUser" +
                                    " LEFT JOIN FETCH r.reviewedCompany" +
                                    " JOIN FETCH r.reservation res" +
                                    " JOIN FETCH res.serviceTimeSlot ts" +
                                    " JOIN FETCH ts.service" +
                                    " WHERE (r.reviewedCompany = :company" +
                                    "   OR r.reviewedUser.employerCompany = :company)" +
                                    " ORDER BY r.createdAt DESC", Review.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
