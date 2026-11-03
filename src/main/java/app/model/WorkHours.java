package app.model;

import app.enums.DayOfWeek;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "work_hours")
public class WorkHours {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    @OneToMany(mappedBy = "workHours", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Break> breaks = new ArrayList<>();

    protected WorkHours() {
    }

    public WorkHours(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, Company company) {
        LocalDateTime now = LocalDateTime.now();
        validateWorkHoursData(dayOfWeek, startTime, endTime);
        validateCompany(company);
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.company = company;
        this.createdAt = now;
        this.updatedAt = now;
        company.addWorkHoursReference(this);
    }

    public WorkHours(int id, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, Company company, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateWorkHoursData(dayOfWeek, startTime, endTime);
        validateCompany(company);
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.company = company;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        company.addWorkHoursReference(this);
    }

    private void validateWorkHoursData(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Day of the week cannot be null.");
        }
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time cannot be null.");
        }
        if (endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("End time cannot be before start time.");
        }
    }

    private void validateCompany(Company company) {
        if (company == null) {
            throw new IllegalArgumentException("Company cannot be null.");
        }
    }

    public int getId() {
        return id;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Company getCompany() {
        return company;
    }

    public List<Break> getBreaks() {
        return Collections.unmodifiableList(breaks);
    }

    public void updateDetails(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        validateWorkHoursData(dayOfWeek, startTime, endTime);
        validateBreaksFitWithinHours(startTime, endTime);
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOnBreak(LocalTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Time cannot be null.");
        }
        return breaks.stream().anyMatch(workBreak -> workBreak.covers(time));
    }

    public void addBreak(Break workBreak) {
        if (workBreak == null) {
            throw new IllegalArgumentException("Break cannot be null.");
        }

        if (!breaks.contains(workBreak)) {
            breaks.add(workBreak);
            workBreak.setWorkHoursReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    private void validateBreaksFitWithinHours(LocalTime startTime, LocalTime endTime) {
        boolean breakOutsideHours = breaks.stream()
                .anyMatch(workBreak -> workBreak.getStartTime().isBefore(startTime)
                        || workBreak.getEndTime().isAfter(endTime));

        if (breakOutsideHours) {
            throw new IllegalStateException(
                    "Work hours cannot be shortened below an existing break's interval."
            );
        }
    }

    void setCompanyReference(Company company) {
        this.company = company;
    }

    void addBreakReference(Break workBreak) {
        if (!breaks.contains(workBreak)) {
            breaks.add(workBreak);
        }
    }

    void removeBreakReference(Break workBreak) {
        breaks.remove(workBreak);
    }
}
