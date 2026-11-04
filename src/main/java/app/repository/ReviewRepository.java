package app.repository;

import app.model.Company;
import app.model.Review;
import app.model.User;

import java.util.List;

public class ReviewRepository extends JpaRepository<Review> {

    public ReviewRepository() {
        super(Review.class);
    }

    public List<Object[]> findAverageRatingsByCompany() {
        return many(Object[].class,
                "SELECT r.reviewedCompany.id, AVG(r.rating) FROM Review r "
                        + "WHERE r.isActive = true AND r.reviewedCompany IS NOT NULL "
                        + "GROUP BY r.reviewedCompany.id");
    }

    public List<Review> findAllWithDetails() {
        return many("SELECT r FROM Review r"
                + " JOIN FETCH r.author"
                + " LEFT JOIN FETCH r.reviewedUser"
                + " LEFT JOIN FETCH r.reviewedCompany"
                + " JOIN FETCH r.reservation");
    }

    public List<Review> findByAuthorWithDetails(User author) {
        return many("SELECT r FROM Review r"
                        + " LEFT JOIN FETCH r.reviewedUser"
                        + " LEFT JOIN FETCH r.reviewedCompany"
                        + " JOIN FETCH r.reservation res"
                        + " JOIN FETCH res.serviceTimeSlot ts"
                        + " JOIN FETCH ts.service"
                        + " WHERE r.author = :author"
                        + " ORDER BY r.createdAt DESC",
                "author", author);
    }

    public List<Review> findByCompanyWithDetails(Company company) {
        return many("SELECT r FROM Review r"
                        + " JOIN FETCH r.author"
                        + " LEFT JOIN FETCH r.reviewedUser"
                        + " LEFT JOIN FETCH r.reviewedCompany"
                        + " JOIN FETCH r.reservation res"
                        + " JOIN FETCH res.serviceTimeSlot ts"
                        + " JOIN FETCH ts.service"
                        + " WHERE (r.reviewedCompany = :company"
                        + "   OR r.reviewedUser.employerCompany = :company)"
                        + " ORDER BY r.createdAt DESC",
                "company", company);
    }
}
