package com.hotelservicesbackend.service;

import com.hotelservicesbackend.dto.staff.StaffMemberResponse;
import com.hotelservicesbackend.entity.Agent;
import com.hotelservicesbackend.entity.Departement;
import com.hotelservicesbackend.entity.Personnel;
import com.hotelservicesbackend.entity.enums.Role;
import com.hotelservicesbackend.repository.*;
import com.hotelservicesbackend.util.HotelTime;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class StaffAvailabilityTest {

    @Test
    void badgeDisponibiliteRespecteHorairesEtStatutAgent() {
        var demandes = mock(DemandeRepository.class);
        var employes = mock(EmployeRepository.class);
        var utilisateurs = mock(UtilisateurRepository.class);
        var service = new StaffService(demandes, employes, utilisateurs, mock(ServiceRepository.class),
                mock(ClientRepository.class), mock(ReservationRepository.class), mock(ChambreRepository.class),
                mock(ReceptionnisteRepository.class), mock(AffectationRepository.class),
                mock(DepartementRepository.class), mock(RealtimeNotificationService.class),
                mock(HistoriqueDemandeService.class));

        var dept = new Departement();
        dept.setIdDepartement(1L);
        var supervisor = new Personnel();
        supervisor.setIdUtilisateur(1L);
        supervisor.setRole(Role.PERSONNEL);
        supervisor.setDepartement(dept);
        var agent = new Agent();
        agent.setIdUtilisateur(2L);
        agent.setRole(Role.EMPLOYE);
        agent.setActif(true);
        agent.setDisponible(true);
        agent.setDepartement(dept);
        LocalTime now = HotelTime.currentTime();
        LocalDate today = HotelTime.today();
        agent.setHeureDebut(LocalDateTime.of(today, now.plusHours(1)));
        agent.setHeureFin(LocalDateTime.of(today, now.plusHours(2)));

        when(utilisateurs.findByEmail("supervisor@example.test")).thenReturn(Optional.of(supervisor));
        when(employes.findById(1L)).thenReturn(Optional.of(supervisor));
        when(employes.findByDepartementIdDepartement(1L)).thenReturn(List.of(supervisor, agent));
        when(demandes.countByEmployeAssigne_IdUtilisateurAndStatutIn(eq(2L), anyCollection())).thenReturn(0L);

        List<StaffMemberResponse> team = service.getDepartmentTeamForSupervisor("supervisor@example.test");

        assertFalse(team.get(0).disponible(), "Un agent hors de son horaire ne doit pas apparaître disponible");

        agent.setHeureDebut(LocalDateTime.of(today, now.minusHours(1)));
        agent.setHeureFin(LocalDateTime.of(today, now.plusHours(1)));
        team = service.getDepartmentTeamForSupervisor("supervisor@example.test");
        assertTrue(team.get(0).disponible(), "Un agent actif, disponible et dans son horaire doit apparaître disponible");

        agent.setDisponible(false);
        team = service.getDepartmentTeamForSupervisor("supervisor@example.test");
        assertFalse(team.get(0).disponible(), "Un agent marqué indisponible ne doit pas apparaître disponible");
    }
}
