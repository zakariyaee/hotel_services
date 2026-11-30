package com.hotelservicesbackend.dto.competence;

import jakarta.validation.constraints.NotBlank;

public record CompetenceRequest(
        @NotBlank(message = "Le nom de la compétence est obligatoire") String nom,
        String description
) {}
