package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.competence.CompetenceRequest;
import com.hotelservicesbackend.dto.competence.ServiceCompetenceRequest;
import com.hotelservicesbackend.entity.Competence;
import com.hotelservicesbackend.entity.Service;
import com.hotelservicesbackend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CompetenceServiceTest {
    private final CompetenceRepository catalogue = mock(CompetenceRepository.class);
    private final EmployeCompetenceRepository employes = mock(EmployeCompetenceRepository.class);
    private final ServiceCompetenceRepository exigences = mock(ServiceCompetenceRepository.class);
    private final ServiceRepository services = mock(ServiceRepository.class);
    private final CompetenceService service = new CompetenceService(catalogue, employes,
            mock(EmployeRepository.class), exigences, services);

    @Test
    void refuseUnNomDeCompetenceDejaUtilise() {
        when(catalogue.findByNomIgnoreCase("Accueil")).thenReturn(Optional.of(new Competence()));

        var erreur = assertThrows(ResponseStatusException.class,
                () -> service.create(new CompetenceRequest(" Accueil ", null)));

        assertEquals(HttpStatus.CONFLICT, erreur.getStatusCode());
        verify(catalogue, never()).save(any());
    }

    @Test
    void protegeUneCompetenceAttribueeContreLaSuppression() {
        when(catalogue.findById(7L)).thenReturn(Optional.of(new Competence()));
        when(employes.existsByCompetence_IdCompetence(7L)).thenReturn(true);

        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ResponseStatusException.class, () -> service.delete(7L)).getStatusCode());

        verify(catalogue, never()).delete(any());
    }

    @Test
    void exigeUneCompetenceParDefautEtNormaliseUnNiveauExplicite() {
        var competence = new Competence();
        competence.setIdCompetence(7L);
        when(catalogue.findById(7L)).thenReturn(Optional.of(competence));
        when(services.findById(4L)).thenReturn(Optional.of(new Service()));
        when(exigences.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var valeurParDefaut = service.requireForService(4L, new ServiceCompetenceRequest(7L, null, null));
        var facultative = service.requireForService(4L, new ServiceCompetenceRequest(7L, " expert ", false));

        assertEquals("DEBUTANT", valeurParDefaut.niveauMinimum());
        assertTrue(valeurParDefaut.obligatoire());
        assertEquals("EXPERT", facultative.niveauMinimum());
        assertFalse(facultative.obligatoire());
    }
}
