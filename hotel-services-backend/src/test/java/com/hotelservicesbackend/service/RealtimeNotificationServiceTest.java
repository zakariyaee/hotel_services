package com.hotelservicesbackend.service;

import com.hotelservicesbackend.entity.*;
import com.hotelservicesbackend.entity.enums.Role;
import com.hotelservicesbackend.repository.*;
import com.hotelservicesbackend.websocket.NotificationWebSocketHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RealtimeNotificationServiceTest {

    @AfterEach
    void clearTransactionSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void persisteEtDiffuseAlerteQuandAucunEmployeNestDisponible() {
        var notifications = mock(NotificationRepository.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var employes = mock(EmployeRepository.class);
        var socket = mock(NotificationWebSocketHandler.class);
        var service = new RealtimeNotificationService(notifications, utilisateurs, employes,
                mock(ReservationRepository.class), socket, mock(DemandeRepository.class), 15);

        var dept = new Departement();
        dept.setIdDepartement(5L);
        var hotelService = new com.hotelservicesbackend.entity.Service();
        hotelService.setIdService(2L);
        hotelService.setNom("Room service");
        hotelService.setDepartement(dept);
        var demande = new Demande();
        demande.setIdDemande(14L);
        demande.setReferenceDemande("DEM-14");
        demande.setService(hotelService);
        var agent = new Employe();
        agent.setIdUtilisateur(31L);
        agent.setRole(Role.EMPLOYE);
        var receptionist = new Utilisateur();
        receptionist.setIdUtilisateur(32L);
        receptionist.setRole(Role.RECEPTIONNISTE);
        var admin = new Utilisateur();
        admin.setIdUtilisateur(33L);
        admin.setRole(Role.ADMIN);
        when(employes.findByDepartementIdDepartement(5L)).thenReturn(List.of(agent));
        when(utilisateurs.findAll()).thenReturn(List.of(receptionist, admin));
        when(notifications.existsByCleAlerte(anyString())).thenReturn(false);
        List<Notification> saved = new ArrayList<>();
        when(notifications.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification notification = invocation.getArgument(0);
            saved.add(notification);
            return notification;
        });

        TransactionSynchronizationManager.initSynchronization();
        service.notifyNoEmployeeAvailable(demande);

        assertEquals(List.of(agent, receptionist, admin), saved.stream().map(Notification::getUtilisateur).toList());
        assertEquals(3, saved.stream().map(Notification::getCleAlerte).distinct().count());
        verifyNoInteractions(socket);
        TransactionSynchronizationManager.getSynchronizations().forEach(s -> s.afterCommit());
        verify(socket).sendToDepartment(eq(5L), any());
        verify(socket).sendToReceptionAndAdmin(any());
    }

    @Test
    void annulationEstPersisteePourClientEquipeReceptionEtAdmin() {
        var notifications = mock(NotificationRepository.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var employes = mock(EmployeRepository.class);
        var socket = mock(NotificationWebSocketHandler.class);
        var reservations = mock(ReservationRepository.class);
        var service = new RealtimeNotificationService(notifications, utilisateurs, employes,
                reservations, socket, mock(DemandeRepository.class), 15);

        var dept = new Departement();
        dept.setIdDepartement(6L);
        var hotelService = new com.hotelservicesbackend.entity.Service();
        hotelService.setIdService(3L);
        hotelService.setNom("Ménage");
        hotelService.setDepartement(dept);
        var client = new Client();
        client.setIdUtilisateur(41L);
        var assignee = new Employe();
        assignee.setIdUtilisateur(42L);
        assignee.setRole(Role.EMPLOYE);
        var receptionist = new Utilisateur();
        receptionist.setIdUtilisateur(43L);
        receptionist.setRole(Role.RECEPTIONNISTE);
        var admin = new Utilisateur();
        admin.setIdUtilisateur(44L);
        admin.setRole(Role.ADMIN);
        var demande = new Demande();
        demande.setIdDemande(15L);
        demande.setReferenceDemande("DEM-15");
        demande.setClient(client);
        demande.setService(hotelService);
        demande.setEmployeAssigne(assignee);
        when(reservations.findByClient_IdUtilisateur(41L)).thenReturn(List.of());
        when(utilisateurs.findAll()).thenReturn(List.of(receptionist, admin));
        when(notifications.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();
        service.notifyTaskCancelled(demande, "Client indisponible");

        var captor = org.mockito.ArgumentCaptor.forClass(Notification.class);
        verify(notifications, times(4)).save(captor.capture());
        assertEquals(List.of(client, assignee, receptionist, admin),
                captor.getAllValues().stream().map(Notification::getUtilisateur).toList());
        TransactionSynchronizationManager.getSynchronizations().forEach(s -> s.afterCommit());
        verify(socket).sendToUser(eq(41L), any());
        verify(socket).sendToReceptionAndAdmin(any());
        verify(socket).sendToDepartment(eq(6L), any());
    }
}
