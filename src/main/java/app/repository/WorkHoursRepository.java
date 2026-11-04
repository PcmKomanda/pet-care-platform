package app.repository;

import app.enums.DayOfWeek;
import app.model.Break;
import app.model.Company;
import app.model.WorkHours;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

public class WorkHoursRepository extends JpaRepository<WorkHours> {

    public WorkHoursRepository() {
        super(WorkHours.class);
    }

    public void createWithBreaks(int companyId, DayOfWeek day, LocalTime startTime,
                                 LocalTime endTime, List<LocalTime[]> desiredBreaks) {
        inTransaction(em -> {
            Company company = em.find(Company.class, companyId);
            WorkHours workHours = new WorkHours(day, startTime, endTime, company);
            em.persist(workHours);
            for (LocalTime[] times : desiredBreaks) {
                em.persist(new Break(times[0], times[1], workHours));
            }
        });
    }

    public void updateWithBreaks(int id, DayOfWeek day, LocalTime startTime,
                                 LocalTime endTime, List<LocalTime[]> desiredBreaks) {
        inTransaction(em -> {
            WorkHours workHours = em.createQuery(
                            "SELECT w FROM WorkHours w LEFT JOIN FETCH w.breaks WHERE w.id = :id",
                            WorkHours.class)
                    .setParameter("id", id)
                    .getSingleResult();

            for (Break existing : workHours.getBreaks()) {
                boolean stillWanted = desiredBreaks.stream().anyMatch(times ->
                        times[0].equals(existing.getStartTime()) && times[1].equals(existing.getEndTime()));
                if (!stillWanted) {
                    em.remove(existing);
                }
            }
            em.flush();
            em.clear();
            workHours = em.createQuery(
                            "SELECT w FROM WorkHours w LEFT JOIN FETCH w.breaks WHERE w.id = :id",
                            WorkHours.class)
                    .setParameter("id", id)
                    .getSingleResult();

            workHours.updateDetails(day, startTime, endTime);

            for (LocalTime[] times : desiredBreaks) {
                boolean alreadyExists = workHours.getBreaks().stream().anyMatch(existing ->
                        times[0].equals(existing.getStartTime()) && times[1].equals(existing.getEndTime()));
                if (!alreadyExists) {
                    em.persist(new Break(times[0], times[1], workHours));
                }
            }
        });
    }

    public WorkHours findByIdWithBreaks(int id) {
        return findByIdFetching(id, "breaks");
    }

    public List<WorkHours> findByCompanyWithBreaks(Company company) {
        return many("SELECT w FROM WorkHours w LEFT JOIN FETCH w.breaks "
                        + "WHERE w.company = :company",
                "company", company)
                .stream()
                .sorted(Comparator.comparing(WorkHours::getDayOfWeek))
                .toList();
    }
}
