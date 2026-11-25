package com.example.kursinisapi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "service_photos")
public class ServicePhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String fileUrl;
    private String description;
    private LocalDateTime uploadedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_report_id", nullable = false)
    private ServiceReport serviceReport;

    protected ServicePhoto() {
    }

    public ServicePhoto(String fileUrl, String description, ServiceReport serviceReport) {
        validateServicePhotoData(fileUrl);
        validateServiceReport(serviceReport);
        this.fileUrl = fileUrl;
        this.description = description;
        this.serviceReport = serviceReport;
        this.uploadedAt = LocalDateTime.now();
        serviceReport.addPhotoReference(this);
    }

    public ServicePhoto(int id, String fileUrl, String description, LocalDateTime uploadedAt, ServiceReport serviceReport) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateServicePhotoData(fileUrl);
        validateServiceReport(serviceReport);
        if (uploadedAt == null) {
            throw new IllegalArgumentException("Uploaded timestamp cannot be null.");
        }
        this.id = id;
        this.fileUrl = fileUrl;
        this.description = description;
        this.uploadedAt = uploadedAt;
        this.serviceReport = serviceReport;
        serviceReport.addPhotoReference(this);
    }

    private void validateServicePhotoData(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            throw new IllegalArgumentException("File URL cannot be empty.");
        }
    }

    private void validateServiceReport(ServiceReport serviceReport) {
        if (serviceReport == null) {
            throw new IllegalArgumentException("Service report cannot be null.");
        }
    }

    void setServiceReportReference(ServiceReport serviceReport) {
        this.serviceReport = serviceReport;
    }

}
