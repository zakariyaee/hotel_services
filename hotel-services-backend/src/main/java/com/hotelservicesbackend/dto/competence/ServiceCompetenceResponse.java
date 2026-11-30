package com.hotelservicesbackend.dto.competence;

public record ServiceCompetenceResponse(
        Long idServiceCompetence,
        Long idCompetence,
        String nomCompetence,
        String niveauMinimum,
        boolean obligatoire
) {}
