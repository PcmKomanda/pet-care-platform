package app.model;

import java.time.LocalDateTime;

public class ServicePhoto {
    private int id;
    private final String fileUrl;
    private String description;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ServicePhoto(String fileUrl, String description) {
        validateServicePhotoData(fileUrl);
        this.fileUrl = fileUrl;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public ServicePhoto(int id, String fileUrl, String description, LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateServicePhotoData(fileUrl);
        this.id = id;
        this.fileUrl = fileUrl;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private void validateServicePhotoData(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            throw new IllegalArgumentException("File URL cannot be empty.");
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
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

}