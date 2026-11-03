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

    /** Loads the employees of one company, for the company manager's employees section. */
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
}
