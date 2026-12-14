package com.monapp.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDocumentRequest(
        @NotBlank(message = "Le titre est obligatoire") @Size(max = 255, message = "Le titre ne peut pas dépasser 255 caractères") String title,

        @Size(max = 2000, message = "La description est trop longue") String description) {
}