package app.model;

import java.time.LocalDateTime;

public class ServicePhoto {
    private int id;
    private final String fileUrl;
    private String description;
    private final LocalDateTime uploadedAt;

    private ServiceReport serviceReport;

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

    public int getId() {
        return id;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public ServiceReport getServiceReport() {
        return serviceReport;
    }

    void setServiceReportReference(ServiceReport serviceReport) {
        this.serviceReport = serviceReport;
    }

}
