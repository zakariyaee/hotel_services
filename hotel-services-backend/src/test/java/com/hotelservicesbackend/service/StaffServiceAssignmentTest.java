package com.hotelservicesbackend.service;

import com.hotelservicesbackend.entity.Demande;
import com.hotelservicesbackend.entity.Employe;
import com.hotelservicesbackend.entity.Utilisateur;
import com.hotelservicesbackend.entity.enums.Role;
import com.hotelservicesbackend.entity.enums.StatutDemande;
import com.hotelservicesbackend.repository.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StaffServiceAssignmentTest {

    @Test
    void propageEchecDePersistanceDeAffectation() {
        var demandes = mock(DemandeRepository.class);
        var employes = mock(EmployeRepository.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var affectations = mock(AffectationRepository.class);
        var notifications = mock(RealtimeNotificationService.class);
        var service = new StaffService(demandes, employes, utilisateurs, mock(ServiceRepository.class),
                mock(ClientRepository.class), mock(ReservationRepository.class), mock(ChambreRepository.class),
                mock(ReceptionnisteRepository.class), affectations, mock(DepartementRepository.class),
                notifications, mock(HistoriqueDemandeService.class));

        var admin = new Utilisateur();
        admin.setIdUtilisateur(1L);
        admin.setRole(Role.ADMIN);
        var employee = new Employe();
        employee.setIdUtilisateur(2L);
        employee.setRole(Role.EMPLOYE);
        var demande = new Demande();
        demande.setIdDemande(7L);
        demande.setStatut(StatutDemande.EN_ATTENTE);

        when(utilisateurs.findByEmail("admin@hotel.test")).thenReturn(Optional.of(admin));
        when(demandes.verrouillerPourSuivi(7L)).thenReturn(Optional.of(demande));
        when(employes.findById(2L)).thenReturn(Optional.of(employee));
        when(demandes.save(any(Demande.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(affectations.save(any())).thenThrow(new IllegalStateException("database write failed"));

        assertThrows(IllegalStateException.class,
                () -> service.assignTask(7L, 2L, "admin@hotel.test"));

        verify(affectations).save(any());
        verifyNoInteractions(notifications);
    }
}
