package app.repository;

import app.model.WorkHours;

public class WorkHoursRepository extends JpaRepository<WorkHours> {

    public WorkHoursRepository() {
        super(WorkHours.class);
    }
}
