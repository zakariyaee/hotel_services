package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.DemandeUpdateRequest;
import com.hotelservicesbackend.entity.Client;
import com.hotelservicesbackend.entity.Demande;
import com.hotelservicesbackend.entity.enums.Role;
import com.hotelservicesbackend.entity.enums.StatutDemande;
import com.hotelservicesbackend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DemandeServiceAnnulationTest {

    @Test
    void clientPeutAnnulerSaDemandeAvantLaLimiteEtEstNotifie() {
        var fixture = fixture();
        when(fixture.demandes.verrouillerPourSuivi(8L)).thenReturn(Optional.of(fixture.demande));
        when(fixture.utilisateurs.findByEmail("client@example.test")).thenReturn(Optional.of(fixture.client));
        when(fixture.demandes.save(any(Demande.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var updated = fixture.service.update(8L,
                new DemandeUpdateRequest(null, StatutDemande.ANNULEE, null, "Changement de plan", null),
                "client@example.test");

        assertEquals(StatutDemande.ANNULEE, updated.getStatut());
        verify(fixture.notifications).notifyTaskCancelled(fixture.demande, "Changement de plan");
    }

    @Test
    void refuseAnnulationQuandInterventionEstEnCoursMemeSiLeDelaiResteOuvert() {
        var fixture = fixture();
        fixture.demande.setStatut(StatutDemande.EN_COURS);
        when(fixture.demandes.verrouillerPourSuivi(8L)).thenReturn(Optional.of(fixture.demande));
        when(fixture.utilisateurs.findByEmail("client@example.test")).thenReturn(Optional.of(fixture.client));

        var erreur = assertThrows(ResponseStatusException.class, () -> fixture.service.update(8L,
                new DemandeUpdateRequest(null, StatutDemande.ANNULEE, null, null, null), "client@example.test"));

        assertEquals(HttpStatus.CONFLICT, erreur.getStatusCode());
        assertEquals(StatutDemande.EN_COURS, fixture.demande.getStatut());
        verify(fixture.demandes, never()).save(any());
        verifyNoInteractions(fixture.notifications);
    }

    @Test
    void interditAnnulationDeLaDemandeDUnAutreClient() {
        var fixture = fixture();
        var autre = new Client();
        autre.setIdUtilisateur(5L);
        autre.setRole(Role.CLIENT);
        when(fixture.demandes.verrouillerPourSuivi(8L)).thenReturn(Optional.of(fixture.demande));
        when(fixture.utilisateurs.findByEmail("autre@example.test")).thenReturn(Optional.of(autre));

        var erreur = assertThrows(ResponseStatusException.class, () -> fixture.service.update(8L,
                new DemandeUpdateRequest(null, StatutDemande.ANNULEE, null, null, null), "autre@example.test"));

        assertEquals(HttpStatus.FORBIDDEN, erreur.getStatusCode());
        assertEquals(StatutDemande.EN_ATTENTE, fixture.demande.getStatut());
        verify(fixture.demandes, never()).save(any());
        verifyNoInteractions(fixture.notifications);
    }

    @Test
    void refuseAnnulationApresLaLimite() {
        var fixture = fixture();
        fixture.demande.setLimiteAnnulation(Instant.now().minusSeconds(1));
        when(fixture.demandes.verrouillerPourSuivi(8L)).thenReturn(Optional.of(fixture.demande));
        when(fixture.utilisateurs.findByEmail("client@example.test")).thenReturn(Optional.of(fixture.client));

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> fixture.service.update(8L,
                new DemandeUpdateRequest(null, StatutDemande.ANNULEE, null, null, null),
                "client@example.test"));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(fixture.demandes, never()).save(any(Demande.class));
        verifyNoInteractions(fixture.notifications);
    }

    private Fixture fixture() {
        var demandes = mock(DemandeRepository.class);
        var notifications = mock(RealtimeNotificationService.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var client = new Client();
        client.setIdUtilisateur(4L);
        client.setRole(Role.CLIENT);
        var demande = new Demande();
        demande.setIdDemande(8L);
        demande.setClient(client);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande.setLimiteAnnulation(Instant.now().plusSeconds(300));
        var service = new DemandeService(demandes, mock(ServiceRepository.class), mock(ClientRepository.class),
                mock(ReservationRepository.class), notifications, utilisateurs, mock(HistoriqueDemandeService.class));
        return new Fixture(service, demandes, notifications, utilisateurs, client, demande);
    }

    private record Fixture(DemandeService service, DemandeRepository demandes,
                           RealtimeNotificationService notifications, UtilisateurRepository utilisateurs,
                           Client client, Demande demande) {}
}
