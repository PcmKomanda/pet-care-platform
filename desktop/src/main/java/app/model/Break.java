package app.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "breaks")
public class Break {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_hours_id", nullable = false)
    private WorkHours workHours;

    protected Break() {
    }

    public Break(LocalTime startTime, LocalTime endTime, WorkHours workHours) {
        LocalDateTime now = LocalDateTime.now();
        validateBreakData(startTime, endTime, workHours);
        this.startTime = startTime;
        this.endTime = endTime;
        this.workHours = workHours;
        this.createdAt = now;
        this.updatedAt = now;
        workHours.addBreakReference(this);
    }

    public Break(int id, LocalTime startTime, LocalTime endTime, WorkHours workHours, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateBreakData(startTime, endTime, workHours);
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated date cannot be before created date.");
        }
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.workHours = workHours;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        workHours.addBreakReference(this);
    }

    private void validateBreakData(LocalTime startTime, LocalTime endTime, WorkHours workHours) {
        if (workHours == null) {
            throw new IllegalArgumentException("Work hours cannot be null.");
        }
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Break start time and end time cannot be null.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Break end time must be after break start time.");
        }
        if (startTime.isBefore(workHours.getStartTime()) || endTime.isAfter(workHours.getEndTime())) {
            throw new IllegalArgumentException("Break must fit within the work hours interval.");
        }
    }

    public int getId() {
        return id;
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

    public WorkHours getWorkHours() {
        return workHours;
    }

    public void updateDetails(LocalTime startTime, LocalTime endTime) {
        if (this.workHours == null) {
            throw new IllegalStateException("Break must belong to work hours.");
        }
        validateBreakData(startTime, endTime, this.workHours);
        this.startTime = startTime;
        this.endTime = endTime;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean covers(LocalTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Time cannot be null.");
        }
        return !startTime.isAfter(time) && endTime.isAfter(time);
    }

    void setWorkHoursReference(WorkHours workHours) {
        this.workHours = workHours;
    }
}
