package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.DemandeRequest;
import com.hotelservicesbackend.entity.*;
import com.hotelservicesbackend.entity.enums.*;
import com.hotelservicesbackend.repository.*;
import java.util.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

    @Test
    void affecteUneDemandeEnAttenteQuandUnEmployeDevientDisponible() {
        var demandes = mock(DemandeRepository.class);
        var employes = mock(EmployeRepository.class);
        var affectations = mock(AffectationRepository.class);
        var notifications = mock(RealtimeNotificationService.class);
        var moteur = new DemandeService(demandes, mock(ServiceRepository.class), mock(ClientRepository.class),
                mock(ReservationRepository.class), notifications, mock(UtilisateurRepository.class),
                mock(HistoriqueDemandeService.class), employes, mock(EmployeCompetenceRepository.class),
                mock(ServiceCompetenceRepository.class), affectations);

        var dept = new Departement();
        dept.setIdDepartement(1L);
        var service = new Service();
        service.setIdService(2L);
        service.setDepartement(dept);
        var demande = new Demande();
        demande.setIdDemande(9L);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande.setService(service);
        var agent = new Agent();
        agent.setIdUtilisateur(3L);
        agent.setRole(Role.EMPLOYE);
        agent.setDisponible(true);
        when(demandes.verrouillerPourSuivi(9L)).thenReturn(Optional.of(demande));
        when(employes.findByDepartementIdDepartement(1L)).thenReturn(List.of(agent));
        when(demandes.save(any(Demande.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertTrue(moteur.reessayerAffectationAutomatique(9L));

        assertEquals(agent, demande.getEmployeAssigne());
        assertEquals(StatutDemande.PRISE_EN_CHARGE, demande.getStatut());
        verify(affectations).save(any(Affectation.class));
        verify(notifications).notifyTaskAssigned(demande, agent, null);
    }

    @Test
    void neAffectePasUnAgentEnDehorsDeSesHoraires() {
        var demandes = mock(DemandeRepository.class);
        var employes = mock(EmployeRepository.class);
        var service = new DemandeService(demandes, mock(ServiceRepository.class), mock(ClientRepository.class),
                mock(ReservationRepository.class), mock(RealtimeNotificationService.class), mock(UtilisateurRepository.class),
                mock(HistoriqueDemandeService.class), employes, mock(EmployeCompetenceRepository.class),
                mock(ServiceCompetenceRepository.class), mock(AffectationRepository.class));

        var dept = new Departement();
        dept.setIdDepartement(1L);
        var hotelService = new Service();
        hotelService.setIdService(2L);
        hotelService.setDepartement(dept);
        var demande = new Demande();
        demande.setIdDemande(10L);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande.setService(hotelService);
        var agent = new Agent();
        agent.setIdUtilisateur(3L);
        agent.setRole(Role.EMPLOYE);
        agent.setDisponible(true);
        LocalTime now = LocalTime.now();
        agent.setHeureDebut(LocalDateTime.of(LocalDate.now(), now.plusHours(1)));
        agent.setHeureFin(LocalDateTime.of(LocalDate.now(), now.plusHours(2)));

        when(demandes.verrouillerPourSuivi(10L)).thenReturn(Optional.of(demande));
        when(employes.findByDepartementIdDepartement(1L)).thenReturn(List.of(agent));

        assertFalse(service.reessayerAffectationAutomatique(10L));
        verify(demandes, never()).save(any(Demande.class));
    }
}
