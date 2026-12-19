package app.repository;

import app.model.Company;
import app.model.User;
import app.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class UserRepository extends JpaRepository<User> {

    public UserRepository() {
        super(User.class);
    }

    public User findByUsername(String username) {
        return first("SELECT u FROM User u WHERE u.username = :username", "username", username);
    }

    public List<User> findAllWithEmployerCompany() {
        return findAllFetching("employerCompany");
    }

    public void updateEmployerCompany(User user, Company company) {
        inTransaction(em -> {
            User managedUser = em.find(User.class, user.getId());
            Company managedCompany = company == null
                    ? null
                    : em.find(Company.class, company.getId());
            managedUser.setEmployerCompany(managedCompany);
        });
    }

    public List<User> findByEmployerCompany(Company company) {
        return many("SELECT u FROM User u WHERE u.employerCompany = :company",
                "company", company);
    }

    public List<User> findByEmployerCompanyWithPerformedServices(Company company) {
        return many("SELECT u FROM User u LEFT JOIN FETCH u.performedServices "
                        + "WHERE u.employerCompany = :company",
                "company", company);
    }

    public List<User> findByEmployerCompanyWithAssignedReservations(Company company) {
        return many("SELECT u FROM User u LEFT JOIN FETCH u.assignedReservations "
                        + "WHERE u.employerCompany = :company",
                "company", company);
    }

    public User findByIdWithEmployerCompany(int id) {
        return findByIdFetching(id, "employerCompany");
    }

    public User findByIdWithPets(int id) {
        return findByIdFetching(id, "pets");
    }

    public User findByIdWithReservations(int id) {
        return findByIdFetching(id, "reservations");
    }

    public User findByIdWithWrittenReviews(int id) {
        return findByIdFetching(id, "writtenReviews");
    }

    public User findByIdWithReceivedReviews(int id) {
        return findByIdFetching(id, "receivedReviews");
    }

    public User findByIdWithComments(int id) {
        return findByIdFetching(id, "comments");
    }

    public User findByIdWithProfileComments(int id) {
        return findByIdFetching(id, "profileComments");
    }

    public User findByIdWithMessages(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u LEFT JOIN FETCH u.sentMessages WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            if (users.isEmpty()) {
                return null;
            }
            em.createQuery("SELECT u FROM User u LEFT JOIN FETCH u.receivedMessages WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.get(0);
        } finally {
            em.close();
        }
    }
}
