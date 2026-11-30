package com.hotelservicesbackend.dto.competence;

import java.time.LocalDate;

public record EmployeCompetenceResponse(
        Long idEmployeCompetence,
        Long idCompetence,
        String nomCompetence,
        String niveau,
        String certification,
        LocalDate dateExpiration
) {}
