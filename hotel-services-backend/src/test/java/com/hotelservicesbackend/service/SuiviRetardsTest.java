package com.hotelservicesbackend.service;

import com.hotelservicesbackend.entity.*;
import com.hotelservicesbackend.entity.enums.*;
import com.hotelservicesbackend.repository.*;
import com.hotelservicesbackend.websocket.NotificationWebSocketHandler;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SuiviRetardsTest {
    @Test
    void escaladeUneFoisParDestinatairePuisIgnoreLaDemandeTerminee() {
        var demandes = mock(DemandeRepository.class);
        var notifications = mock(NotificationRepository.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var employes = mock(EmployeRepository.class);
        var socket = mock(NotificationWebSocketHandler.class);
        var suivi = new RealtimeNotificationService(notifications, utilisateurs, employes,
                mock(ReservationRepository.class), socket, demandes, 15);
        var d = new Demande();
        d.setIdDemande(1L);
        d.setStatut(StatutDemande.EN_COURS);
        d.setTempsTraitementEstime(20);
        var client = new Client();
        client.setIdUtilisateur(1L);
        d.setClient(client);
        var agent = new Employe();
        agent.setIdUtilisateur(2L);
        d.setEmployeAssigne(agent);
        var service = new Service();
        var dept = new Departement();
        dept.setIdDepartement(1L);
        service.setDepartement(dept);
        d.setService(service);
        var chef = new Employe();
        chef.setRole(Role.PERSONNEL);
        chef.setIdUtilisateur(3L);
        var reception = new Utilisateur();
        reception.setIdUtilisateur(4L);
        when(employes.findByDepartementIdDepartement(1L)).thenReturn(List.of(chef));
        when(utilisateurs.findByRole(Role.RECEPTIONNISTE)).thenReturn(List.of(reception));
        when(demandes.verrouillerPourSuivi(1L)).thenReturn(Optional.of(d));
        List<Notification> journal = new ArrayList<>();
        when(notifications.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            journal.add(n);
            return n;
        });
        when(notifications.existsByCleAlerte(anyString())).thenAnswer(inv ->
                journal.stream().anyMatch(n -> n.getCleAlerte().equals(inv.getArgument(0))));
        TransactionSynchronizationManager.initSynchronization();
        try {
            d.setDateCreation(LocalDateTime.now());
            suivi.verifierRetard(1L);
            assertTrue(journal.isEmpty());
            d.setDateCreation(LocalDateTime.now().minusMinutes(21));
            suivi.verifierRetard(1L);
            assertEquals(List.of(agent, chef), journal.stream().map(Notification::getUtilisateur).toList());
            d.setDateCreation(LocalDateTime.now().minusMinutes(36));
            suivi.verifierRetard(1L);
            suivi.verifierRetard(1L);
            assertEquals(List.of(agent, chef, reception, client), journal.stream().map(Notification::getUtilisateur).toList());
            d.setStatut(StatutDemande.TERMINEE);
            journal.clear();
            suivi.verifierRetard(1L);
            assertTrue(journal.isEmpty());
            verifyNoInteractions(socket);
            TransactionSynchronizationManager.getSynchronizations().forEach(s -> s.afterCommit());
            verify(socket, times(4)).sendToUser(anyLong(), any());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
