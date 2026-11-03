package app.model;

import app.enums.DayOfWeek;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class WorkHours {
    private int id;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WorkHours(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        validateWorkHoursData(dayOfWeek, startTime, endTime);
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public WorkHours(int id, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateWorkHoursData(dayOfWeek, startTime, endTime);
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public void updateDetails(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        validateWorkHoursData(dayOfWeek, startTime, endTime);
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.updatedAt = LocalDateTime.now();
    }
}
