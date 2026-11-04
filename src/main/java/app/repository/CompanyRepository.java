package app.repository;

import app.model.Company;
import app.model.User;

import java.util.List;

public class CompanyRepository extends JpaRepository<Company> {

    public CompanyRepository() {
        super(Company.class);
    }

    public List<Company> findAllWithManager() {
        return findAllFetching("manager");
    }

    public Company findByManager(User manager) {
        return first("SELECT c FROM Company c LEFT JOIN FETCH c.services "
                + "WHERE c.manager = :manager", "manager", manager);
    }

    public Company findByManagerWithEmployees(User manager) {
        return first("SELECT c FROM Company c LEFT JOIN FETCH c.employees "
                + "WHERE c.manager = :manager", "manager", manager);
    }

    public Company findByIdWithReviews(int id) {
        return findByIdFetching(id, "reviews");
    }

    public Company findByIdWithProfileComments(int id) {
        return findByIdFetching(id, "profileComments");
    }

    public void removeManager(User manager) {
        inTransaction(em -> em
                .createQuery("UPDATE Company c SET c.manager = null WHERE c.manager = :manager")
                .setParameter("manager", manager)
                .executeUpdate());
    }
}
