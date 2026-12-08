package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.auth.GuestAccessRequest;
import com.hotelservicesbackend.dto.auth.LoginRequest;
import com.hotelservicesbackend.entity.Chambre;
import com.hotelservicesbackend.entity.Client;
import com.hotelservicesbackend.entity.ClientAccessToken;
import com.hotelservicesbackend.entity.Reservation;
import com.hotelservicesbackend.entity.enums.StatutReservation;
import com.hotelservicesbackend.repository.*;
import com.hotelservicesbackend.security.JwtUtil;
import com.hotelservicesbackend.util.HotelTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private static final String EMAIL = "client@example.test";
    private static final String CODE = "RES-DEMO";

    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final ClientAccessTokenRepository passes = mock(ClientAccessTokenRepository.class);
    private final AuthenticationManager authentification = mock(AuthenticationManager.class);
    private final JwtUtil jwt = mock(JwtUtil.class);
    private final UserDetailsService identites = mock(UserDetailsService.class);
    private final ReservationRepository reservations = mock(ReservationRepository.class);
    private final AuthService service = new AuthService(utilisateurs, passes, authentification, jwt,
            identites, mock(EmployeRepository.class), reservations);

    @Test
    void motDePasseInvalideNeProduitPasDeJeton() {
        when(authentification.authenticate(any())).thenThrow(new BadCredentialsException("Identifiants invalides"));

        assertThrows(BadCredentialsException.class, () -> service.login(new LoginRequest(EMAIL, "incorrect")));

        verifyNoInteractions(utilisateurs, reservations, jwt);
    }

    @Test
    void clientSansSejourActifNePeutPasSeConnecter() {
        when(utilisateurs.findByEmail(EMAIL)).thenReturn(Optional.of(client()));
        when(reservations.findByClient_IdUtilisateur(12L)).thenReturn(List.of());

        var erreur = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest(EMAIL, "secret-de-test")));

        assertEquals(HttpStatus.FORBIDDEN, erreur.getStatusCode());
        verifyNoInteractions(jwt);
    }

    @Test
    void passValideOuvreLaSessionDuSejourEtIncrementeLeCompteur() {
        var pass = passDeTest();
        var identite = mock(UserDetails.class);
        when(passes.findByTokenHash(CODE)).thenReturn(Optional.of(pass));
        when(identites.loadUserByUsername(EMAIL)).thenReturn(identite);
        when(jwt.generateGuestToken(identite, 12L, 23L, "203")).thenReturn("jwt-invite");

        var session = service.guestLogin(new GuestAccessRequest(" " + CODE + " "));

        assertEquals("jwt-invite", session.token());
        assertEquals("CLIENT", session.role());
        assertEquals(1, pass.getNbrUtilisations());
        verify(passes).save(pass);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void passRevoqueOuExpireNePeutPasOuvrirDeSession(boolean revoque) {
        var pass = passDeTest();
        pass.setRevoked(revoque);
        if (!revoque) pass.setDateExpiration(HotelTime.now().minusHours(1));
        when(passes.findByTokenHash(CODE)).thenReturn(Optional.of(pass));

        assertThrows(IllegalStateException.class, () -> service.guestLogin(new GuestAccessRequest(CODE)));

        assertEquals(0, pass.getNbrUtilisations());
        verify(passes, never()).save(any());
        verifyNoInteractions(jwt);
    }

    private Client client() {
        var client = new Client();
        client.setIdUtilisateur(12L);
        client.setEmail(EMAIL);
        client.setRole(com.hotelservicesbackend.entity.enums.Role.CLIENT);
        return client;
    }

    private ClientAccessToken passDeTest() {
        var chambre = new Chambre();
        chambre.setNumChambre("203");
        var reservation = new Reservation();
        reservation.setIdReservation(23L);
        reservation.setClient(client());
        reservation.setChambre(chambre);
        reservation.setStatut(StatutReservation.EN_COURS);
        var aujourdHui = HotelTime.today();
        reservation.setDateDebut(aujourdHui.minusDays(1));
        reservation.setDateFin(aujourdHui.plusDays(1));
        var pass = new ClientAccessToken();
        pass.setReservation(reservation);
        pass.setDateExpiration(HotelTime.now().plusHours(1));
        return pass;
    }
}
