package com.monapp.web.dto;

import com.monapp.domain.DocumentEntity;
import com.monapp.domain.DocumentStatus;
import java.time.OffsetDateTime;

public record DocumentResponse(
        Long id,
        String title,
        String description,
        DocumentStatus status,
        OffsetDateTime createdAt) {
    public static DocumentResponse from(DocumentEntity entity) {
        return new DocumentResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getCreatedAt());
    }
}