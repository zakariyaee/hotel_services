package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.DemandeRequest;
import com.hotelservicesbackend.entity.Client;
import com.hotelservicesbackend.entity.Departement;
import com.hotelservicesbackend.entity.Demande;
import com.hotelservicesbackend.entity.Reservation;
import com.hotelservicesbackend.entity.Service;
import com.hotelservicesbackend.entity.enums.Role;
import com.hotelservicesbackend.entity.enums.StatutDemande;
import com.hotelservicesbackend.entity.enums.StatutReservation;
import com.hotelservicesbackend.repository.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AffectationManuelleTest {

    @Test
    void creationLaisseLaDemandeDansLePoolSansAffectationAutomatique() {
        var demandes = mock(DemandeRepository.class);
        var catalogue = mock(ServiceRepository.class);
        var clients = mock(ClientRepository.class);
        var reservations = mock(ReservationRepository.class);
        var notifications = mock(RealtimeNotificationService.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var historiques = mock(HistoriqueDemandeService.class);
        var dept = new Departement();
        dept.setIdDepartement(1L);
        var service = new Service();
        service.setIdService(1L);
        service.setDepartement(dept);
        service.setDisponibilite(true);
        service.setNecessiteSupervision(false);
        var client = new Client();
        client.setIdUtilisateur(1L);
        client.setRole(Role.CLIENT);
        var reservation = new Reservation();
        reservation.setStatut(StatutReservation.EN_COURS);
        reservation.setDateDebut(LocalDate.now().minusDays(1));
        reservation.setDateFin(LocalDate.now().plusDays(1));

        when(catalogue.findById(1L)).thenReturn(Optional.of(service));
        when(clients.findById(1L)).thenReturn(Optional.of(client));
        when(utilisateurs.findByEmail("client")).thenReturn(Optional.of(client));
        when(reservations.findByClient_IdUtilisateur(1L)).thenReturn(List.of(reservation));
        when(demandes.save(any(Demande.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var moteur = new DemandeService(demandes, catalogue, clients, reservations, notifications,
                utilisateurs, historiques);
        var request = new DemandeRequest();
        request.setServiceId(1L);
        request.setClientId(1L);

        Demande created = moteur.create(request, "client");

        assertEquals(StatutDemande.EN_ATTENTE, created.getStatut());
        assertNull(created.getEmployeAssigne());
        verify(notifications).notifyNewDemande(created);
        verify(historiques).record(created, null, StatutDemande.EN_ATTENTE, "client", "Demande créée");
    }
}
