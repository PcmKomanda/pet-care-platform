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
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }

    public List<User> findByEmployerCompany(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.employerCompany = :company",
                            User.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<User> findByEmployerCompanyWithPerformedServices(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u LEFT JOIN FETCH u.performedServices "
                            + "WHERE u.employerCompany = :company", User.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public User findByIdWithEmployerCompany(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em.createQuery(
                            "SELECT u FROM User u LEFT JOIN FETCH u.employerCompany "
                                    + "WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }

    public User findByIdWithPets(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u LEFT JOIN FETCH u.pets WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }

    public User findByIdWithReservations(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u LEFT JOIN FETCH u.reservations WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }

    public User findByIdWithWrittenReviews(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u LEFT JOIN FETCH u.writtenReviews WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }

    public User findByIdWithReceivedReviews(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u LEFT JOIN FETCH u.receivedReviews WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }

    public List<User> findByEmployerCompanyWithAssignedReservations(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u LEFT JOIN FETCH u.assignedReservations "
                            + "WHERE u.employerCompany = :company", User.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public User findByIdWithComments(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u LEFT JOIN FETCH u.comments WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }

    public User findByIdWithProfileComments(int id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<User> users = em
                    .createQuery("SELECT u FROM User u LEFT JOIN FETCH u.profileComments WHERE u.id = :id",
                            User.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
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
            // The second query runs in the same persistence context, so it initializes
            // receivedMessages on the already managed instance (two bags cannot be
            // fetched in a single JPQL query).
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
