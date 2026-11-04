package app.repository;

import app.model.Company;
import app.model.VacationPeriod;

import java.time.LocalDate;
import java.util.List;

public class VacationPeriodRepository extends JpaRepository<VacationPeriod> {

    public VacationPeriodRepository() {
        super(VacationPeriod.class);
    }

    public void createForCompany(int companyId, LocalDate startDate, LocalDate endDate) {
        inTransaction(em -> {
            Company company = em.find(Company.class, companyId);
            em.persist(new VacationPeriod(startDate, endDate, company));
        });
    }

    public List<VacationPeriod> findByCompany(Company company) {
        return many("SELECT v FROM VacationPeriod v WHERE v.company = :company "
                        + "ORDER BY v.startDate",
                "company", company);
    }
}
