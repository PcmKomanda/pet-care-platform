package app.repository;

import app.model.VacationPeriod;

public class VacationPeriodRepository extends JpaRepository<VacationPeriod> {

    public VacationPeriodRepository() {
        super(VacationPeriod.class);
    }
}
