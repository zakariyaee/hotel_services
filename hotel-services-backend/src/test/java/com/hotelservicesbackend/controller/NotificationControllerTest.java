package com.hotelservicesbackend.controller;

import com.hotelservicesbackend.entity.Notification;
import com.hotelservicesbackend.entity.Utilisateur;
import com.hotelservicesbackend.repository.NotificationRepository;
import com.hotelservicesbackend.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationControllerTest {
    private final NotificationRepository notifications = mock(NotificationRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final NotificationController controleur = new NotificationController(notifications, utilisateurs);
    private final Utilisateur client = utilisateur(12L);
    private final UsernamePasswordAuthenticationToken session =
            new UsernamePasswordAuthenticationToken("client@example.test", null);

    @BeforeEach
    void connecterClient() {
        when(utilisateurs.findByEmail(session.getName())).thenReturn(Optional.of(client));
    }

    @Test
    void interditDeMarquerUneNotificationDUnAutreCompte() {
        var notification = new Notification();
        notification.setUtilisateur(utilisateur(14L));
        when(notifications.findById(5L)).thenReturn(Optional.of(notification));

        var erreur = assertThrows(ResponseStatusException.class, () -> controleur.markAsRead(5L, session));

        assertEquals(HttpStatus.FORBIDDEN, erreur.getStatusCode());
        assertNull(notification.getDateLecture());
        verify(notifications, never()).save(any());
    }

    @Test
    void marqueUneNotificationDuCompteCommeLue() {
        var notification = new Notification();
        notification.setUtilisateur(client);
        when(notifications.findById(5L)).thenReturn(Optional.of(notification));

        assertEquals(HttpStatus.OK, controleur.markAsRead(5L, session).getStatusCode());

        assertNotNull(notification.getDateLecture());
        verify(notifications).save(notification);
    }

    @Test
    void marqueToutesLesNotificationsPersonnellesNonLues() {
        var premiere = new Notification();
        var seconde = new Notification();
        var nonLues = List.of(premiere, seconde);
        when(notifications.findByUtilisateur_IdUtilisateurAndDateLectureIsNull(12L)).thenReturn(nonLues);

        assertEquals(HttpStatus.OK, controleur.markAllAsRead(session).getStatusCode());

        assertNotNull(premiere.getDateLecture());
        assertEquals(premiere.getDateLecture(), seconde.getDateLecture());
        verify(notifications).saveAll(nonLues);
    }

    private static Utilisateur utilisateur(long id) {
        var utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(id);
        return utilisateur;
    }
}
