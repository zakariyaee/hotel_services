package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.admin.CreateReservationRequest;
import com.hotelservicesbackend.entity.Chambre;
import com.hotelservicesbackend.entity.Client;
import com.hotelservicesbackend.entity.ClientAccessToken;
import com.hotelservicesbackend.entity.Reservation;
import com.hotelservicesbackend.entity.enums.StatutChambre;
import com.hotelservicesbackend.entity.enums.StatutReservation;
import com.hotelservicesbackend.repository.ChambreRepository;
import com.hotelservicesbackend.repository.ClientAccessTokenRepository;
import com.hotelservicesbackend.repository.ClientRepository;
import com.hotelservicesbackend.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AdminReservationServiceTest {

    @Test
    void creeReservationEtJetonPourUnClientExistant() {
        var reservations = mock(ReservationRepository.class);
        var clients = mock(ClientRepository.class);
        var chambres = mock(ChambreRepository.class);
        var tokens = mock(ClientAccessTokenRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var qr = mock(QrCodeService.class);
        var email = mock(EmailNotificationService.class);
        var service = new AdminReservationService(reservations, clients, chambres, tokens, encoder, qr, email);

        var client = new Client();
        client.setIdUtilisateur(12L);
        client.setNom("Benali");
        client.setPrenom("Sara");
        client.setEmail("sara@example.com");
        var chambre = new Chambre();
        chambre.setIdChambre(3L);
        chambre.setNumChambre("203");
        chambre.setTypeChambre("Standard");
        chambre.setStatut(StatutChambre.DISPONIBLE);
        when(chambres.findById(3L)).thenReturn(Optional.of(chambre));
        when(clients.findById(12L)).thenReturn(Optional.of(client));
        when(clients.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(encoder.encode(anyString())).thenReturn("hash");
        when(qr.generateQrCodeBase64(anyString(), anyInt(), anyInt())).thenReturn("data:image/png;base64,test");
        when(reservations.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            reservation.setIdReservation(51L);
            return reservation;
        });

        LocalDate arrival = LocalDate.of(2027, 2, 1);
        LocalDate departure = LocalDate.of(2027, 2, 4);
        var request = new CreateReservationRequest(12L, null, null, null, null, 3L,
                arrival, departure, "Séjour test");

        var response = service.createReservation(request);

        assertEquals(51L, response.idReservation());
        assertEquals(12L, response.idClient());
        assertEquals("203", response.numChambre());
        assertEquals("EN_COURS", response.statut());
        assertTrue(response.accessCode().startsWith("RES-"));
        assertEquals(StatutChambre.OCCUPEE, chambre.getStatut());
        verify(clients).save(client);
        verify(tokens).save(argThat((ClientAccessToken token) -> token.getReservation() != null
                && token.getReservation().getIdReservation().equals(51L)
                && token.getTokenHash().equals(response.accessCode())));
        verify(reservations).save(argThat(reservation -> reservation.getDateDebut().equals(arrival)
                && reservation.getDateFin().equals(departure)
                && reservation.getStatut() == StatutReservation.EN_COURS));
        verify(email).sendReservationWelcomeEmail(eq("sara@example.com"), anyString(), eq("203"),
                eq("Standard"), eq(arrival), eq(departure), eq(response.accessCode()), anyString(), anyString());
    }

    @Test
    void refuseUneDateDeDepartQuiNeSuitPasLaDateDArrivee() {
        var service = new AdminReservationService(mock(ReservationRepository.class), mock(ClientRepository.class),
                mock(ChambreRepository.class), mock(ClientAccessTokenRepository.class), mock(PasswordEncoder.class),
                mock(QrCodeService.class), mock(EmailNotificationService.class));
        var date = LocalDate.of(2027, 2, 1);
        var request = new CreateReservationRequest(12L, null, null, null, null, 3L,
                date, date, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.createReservation(request));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}
