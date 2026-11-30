package com.hotelservicesbackend.dto.competence;

import jakarta.validation.constraints.NotNull;

public record ServiceCompetenceRequest(
        @NotNull Long idCompetence,
        String niveauMinimum,
        Boolean obligatoire
) {}
