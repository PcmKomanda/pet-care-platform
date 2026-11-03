package app.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vacation_periods")
public class VacationPeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    protected VacationPeriod() {
    }

    public VacationPeriod(LocalDate startDate, LocalDate endDate, Company company) {
        LocalDateTime now = LocalDateTime.now();
        validateVacationPeriodData(startDate, endDate);
        validateCompany(company);
        this.startDate = startDate;
        this.endDate = endDate;
        this.company = company;
        this.createdAt = now;
        this.updatedAt = now;
        company.addVacationPeriodReference(this);
    }

    public VacationPeriod(int id, LocalDate startDate, LocalDate endDate, Company company, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateVacationPeriodData(startDate, endDate);
        validateCompany(company);
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated date cannot be before created date.");
        }
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
        this.company = company;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        company.addVacationPeriodReference(this);
    }

    private void validateVacationPeriodData(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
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

    public void updateDetails(LocalDate startDate, LocalDate endDate) {
        validateVacationPeriodData(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean covers(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    void setCompanyReference(Company company) {
        this.company = company;
    }
}
