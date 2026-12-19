package com.example.kursinisapi.dto;

import com.example.kursinisapi.model.ServicePhoto;

import java.time.LocalDateTime;

public record ServicePhotoResponse(
        int id,
        String fileUrl,
        String description,
        LocalDateTime uploadedAt
) {
    public static ServicePhotoResponse from(ServicePhoto photo) {
        if (photo == null) return null;

        return new ServicePhotoResponse(
                photo.getId(),
                photo.getFileUrl(),
                photo.getDescription(),
                photo.getUploadedAt()
        );
    }
}
