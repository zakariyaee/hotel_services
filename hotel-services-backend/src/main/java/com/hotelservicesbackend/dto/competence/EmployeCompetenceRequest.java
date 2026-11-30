package com.hotelservicesbackend.dto.competence;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmployeCompetenceRequest(
        @NotNull Long idCompetence,
        @NotBlank String niveau,
        String certification,
        LocalDate dateExpiration
) {}
