package app.repository;

import app.model.Company;
import app.model.VacationPeriod;
import app.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;

public class VacationPeriodRepository extends JpaRepository<VacationPeriod> {

    public VacationPeriodRepository() {
        super(VacationPeriod.class);
    }

    public void createForCompany(int companyId, LocalDate startDate, LocalDate endDate) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            em.getTransaction().begin();
            Company company = em.find(Company.class, companyId);
            em.persist(new VacationPeriod(startDate, endDate, company));
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<VacationPeriod> findByCompany(Company company) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT v FROM VacationPeriod v WHERE v.company = :company "
                                    + "ORDER BY v.startDate",
                            VacationPeriod.class)
                    .setParameter("company", company)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
