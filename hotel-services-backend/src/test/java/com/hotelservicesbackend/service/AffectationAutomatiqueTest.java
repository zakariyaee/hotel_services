package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.DemandeRequest;
import com.hotelservicesbackend.entity.*;
import com.hotelservicesbackend.entity.enums.*;
import com.hotelservicesbackend.repository.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AffectationAutomatiqueTest {
    @Test
    void affecteUneDemandeSimplePuisSignaleUneEquipeIndisponible() {
        var demandes = mock(DemandeRepository.class);
        var catalogue = mock(ServiceRepository.class);
        var clients = mock(ClientRepository.class);
        var reservations = mock(ReservationRepository.class);
        var notifications = mock(RealtimeNotificationService.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var equipe = mock(EmployeRepository.class);
        var affectations = mock(AffectationRepository.class);
        var moteur = new DemandeService(demandes, catalogue, clients, reservations, notifications,
                utilisateurs, mock(HistoriqueDemandeService.class), equipe, mock(EmployeCompetenceRepository.class),
                mock(ServiceCompetenceRepository.class), affectations);
        var dept = new Departement();
        dept.setIdDepartement(1L);
        var service = new Service();
        service.setDepartement(dept);
        service.setIdService(1L);
        var client = new Client();
        client.setIdUtilisateur(1L);
        client.setRole(Role.CLIENT);
        var sejour = new Reservation();
        sejour.setStatut(StatutReservation.EN_COURS);
        var agent = new Agent();
        agent.setRole(Role.EMPLOYE);
        agent.setIdUtilisateur(2L);
        agent.setDisponible(true);
        when(catalogue.findById(1L)).thenReturn(Optional.of(service));
        when(clients.findById(1L)).thenReturn(Optional.of(client));
        when(utilisateurs.findByEmail("client")).thenReturn(Optional.of(client));
        when(reservations.findByClient_IdUtilisateur(1L)).thenReturn(List.of(sejour));
        when(equipe.findByDepartementIdDepartement(1L)).thenReturn(List.of(agent));
        when(demandes.save(any(Demande.class))).thenAnswer(i -> i.getArgument(0));
        var req = new DemandeRequest();
        req.setServiceId(1L);
        req.setClientId(1L);
        Demande premiere = moteur.create(req, "client");
        assertEquals(agent, premiere.getEmployeAssigne());
        verify(affectations).save(any(Affectation.class));
        agent.setDisponible(false);
        Demande seconde = moteur.create(req, "client");
        assertEquals(StatutDemande.EN_ATTENTE, seconde.getStatut());
        verify(notifications).notifyNoEmployeeAvailable(seconde);
    }
}
