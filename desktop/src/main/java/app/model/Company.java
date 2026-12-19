package app.model;

import app.enums.DayOfWeek;
import app.enums.ServiceStatus;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "companies")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String description;
    private String address;
    private String city;
    private String phoneNumber;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;
    @OneToMany(mappedBy = "employerCompany")
    private List<User> employees = new ArrayList<>();
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkHours> workHours = new ArrayList<>();
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VacationPeriod> vacationPeriods = new ArrayList<>();
    @OneToMany(mappedBy = "company")
    private List<Service> services = new ArrayList<>();
    @OneToMany(mappedBy = "reviewedCompany")
    private List<Review> reviews = new ArrayList<>();
    @OneToMany(mappedBy = "company")
    private List<Comment> profileComments = new ArrayList<>();

    protected Company() {
    }

    public Company(String name, String description, String address, String city, String phoneNumber, String email, User manager) {
        validateCompanyData(name, address, city, phoneNumber, email);
        this.name = name;
        this.description = description;
        this.address = address;
        this.city = city;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.manager = manager;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;

        if (manager != null) {
            manager.setManagedCompanyReference(this);
        }
    }

    public Company(int id, String name, String description, String address, String city, String phoneNumber, String email, User manager, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateCompanyData(name, address, city, phoneNumber, email);
        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException("Timestamps cannot be null.");
        }

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Updated date cannot be before created date.");
        }
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.city = city;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.manager = manager;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;

        if (manager != null) {
            manager.setManagedCompanyReference(this);
        }
    }

    private void validateCompanyData(String name, String address, String city, String phoneNumber, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Company name cannot be empty.");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Company address cannot be empty.");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Company city cannot be empty.");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Company phone number cannot be empty.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Company email cannot be empty.");
        }

    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public User getManager() {
        return manager;
    }

    public List<User> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public List<Service> getServices() {
        return Collections.unmodifiableList(services);
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    public double getAverageRating() {
        return reviews.stream()
                .filter(review -> Boolean.TRUE.equals(review.getIsActive()))
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }

    public List<Comment> getProfileComments() {
        return Collections.unmodifiableList(profileComments);
    }

    public List<WorkHours> getWorkHours() {
        return Collections.unmodifiableList(workHours);
    }

    public List<VacationPeriod> getVacationPeriods() {
        return Collections.unmodifiableList(vacationPeriods);
    }

    public void addVacationPeriod(VacationPeriod vacationPeriod) {
        if (vacationPeriod == null) {
            throw new IllegalArgumentException("Vacation period cannot be null.");
        }

        if (!vacationPeriods.contains(vacationPeriod)) {
            vacationPeriods.add(vacationPeriod);
            vacationPeriod.setCompanyReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOnVacation(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        return vacationPeriods.stream().anyMatch(vacation -> vacation.covers(date));
    }

    public void addWorkHours(WorkHours workHours) {
        if (workHours == null) {
            throw new IllegalArgumentException("Work hours cannot be null.");
        }

        if (!this.workHours.contains(workHours)) {
            this.workHours.add(workHours);
            workHours.setCompanyReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void addService(Service service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }

        if (!services.contains(service)) {
            services.add(service);
            service.setCompanyReference(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void deactivateService(Service service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null.");
        }

        if (!services.contains(service)) {
            throw new IllegalStateException("This service is not offered by the company.");
        }

        service.changeStatus(ServiceStatus.INACTIVE);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOpenAt(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Date and time cannot be null.");
        }

        if (isOnVacation(dateTime.toLocalDate())) {
            return false;
        }

        DayOfWeek day = DayOfWeek.values()[dateTime.getDayOfWeek().getValue() - 1];
        LocalTime time = dateTime.toLocalTime();

        return workHours.stream().anyMatch(hours ->
                hours.getDayOfWeek() == day
                        && !hours.getStartTime().isAfter(time)
                        && !hours.getEndTime().isBefore(time)
                        && !hours.isOnBreak(time)
        );
    }

    public void updateDetails(String name, String description, String address, String city, String phoneNumber, String email) {
        validateCompanyData(name, address, city, phoneNumber, email);
        this.name = name;
        this.description = description;
        this.address = address;
        this.city = city;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }

    void setManagerReference(User manager) {
        this.manager = manager;
    }

    void addEmployeeReference(User employee) {
        if (!employees.contains(employee)) {
            employees.add(employee);
        }
    }

    void removeEmployeeReference(User employee) {
        employees.remove(employee);
    }

    void addReviewReference(Review review) {
        if (!reviews.contains(review)) {
            reviews.add(review);
        }
    }

    void removeReviewReference(Review review) {
        reviews.remove(review);
    }

    void addProfileCommentReference(Comment comment) {
        if (!profileComments.contains(comment)) {
            profileComments.add(comment);
        }
    }

    void removeProfileCommentReference(Comment comment) {
        profileComments.remove(comment);
    }

    void addWorkHoursReference(WorkHours workHours) {
        if (!this.workHours.contains(workHours)) {
            this.workHours.add(workHours);
        }
    }

    void addVacationPeriodReference(VacationPeriod vacationPeriod) {
        if (!vacationPeriods.contains(vacationPeriod)) {
            vacationPeriods.add(vacationPeriod);
        }
    }

    void removeVacationPeriodReference(VacationPeriod vacationPeriod) {
        vacationPeriods.remove(vacationPeriod);
    }

    void addServiceReference(Service service) {
        if (!services.contains(service)) {
            services.add(service);
        }
    }

    void removeServiceReference(Service service) {
        services.remove(service);
    }
}
