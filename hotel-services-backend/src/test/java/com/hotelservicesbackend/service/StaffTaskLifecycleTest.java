package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.staff.StaffDemandeResponse;
import com.hotelservicesbackend.entity.Demande;
import com.hotelservicesbackend.entity.Employe;
import com.hotelservicesbackend.entity.enums.Role;
import com.hotelservicesbackend.entity.enums.StatutDemande;
import com.hotelservicesbackend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StaffTaskLifecycleTest {
    private final DemandeRepository demandes = mock(DemandeRepository.class);
    private final EmployeRepository employes = mock(EmployeRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final RealtimeNotificationService notifications = mock(RealtimeNotificationService.class);
    private final StaffService service = new StaffService(demandes, employes, utilisateurs, mock(ServiceRepository.class),
            mock(ClientRepository.class), mock(ReservationRepository.class), mock(ChambreRepository.class),
            mock(ReceptionnisteRepository.class), mock(AffectationRepository.class), mock(DepartementRepository.class),
            notifications, mock(HistoriqueDemandeService.class));

    @Test
    void trieLesTachesParDateDeCreationPuisParIdentifiantDecroissant() {
        var employe = connecterEmploye("employe@example.test", 2L);
        var recente = LocalDateTime.of(2026, 12, 7, 12, 0);
        when(demandes.findByEmployeAssigne_IdUtilisateur(2L)).thenReturn(List.of(
                demande(90L, recente.minusDays(1)), demande(2L, recente), demande(7L, recente)));

        assertEquals(List.of(7L, 2L, 90L), service.getEmployeeTasks(employe.getEmail()).stream()
                .map(StaffDemandeResponse::idDemande).toList());
    }

    @Test
    void priseEnChargeDemarreLaTacheEtRefuseUnSecondEmploye() {
        var premier = connecterEmploye("premier@example.test", 2L);
        var second = connecterEmploye("second@example.test", 3L);
        var demande = demande(7L, LocalDateTime.now());
        when(demandes.verrouillerPourSuivi(7L)).thenReturn(Optional.of(demande));
        when(demandes.save(demande)).thenReturn(demande);

        assertEquals(StatutDemande.EN_COURS, service.claimTask(7L, premier.getEmail()).statut());
        var erreur = assertThrows(ResponseStatusException.class, () -> service.claimTask(7L, second.getEmail()));

        assertEquals(HttpStatus.CONFLICT, erreur.getStatusCode());
        assertEquals(premier, demande.getEmployeAssigne());
        assertNotNull(demande.getDateDebutTraitement());
        verify(notifications).notifyTaskClaimed(demande, premier);
    }

    private Employe connecterEmploye(String email, long id) {
        var employe = new Employe();
        employe.setIdUtilisateur(id);
        employe.setEmail(email);
        employe.setRole(Role.EMPLOYE);
        when(utilisateurs.findByEmail(email)).thenReturn(Optional.of(employe));
        when(employes.findById(id)).thenReturn(Optional.of(employe));
        return employe;
    }

    private static Demande demande(long id, LocalDateTime dateCreation) {
        var demande = new Demande();
        demande.setIdDemande(id);
        demande.setDateCreation(dateCreation);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        return demande;
    }
}
