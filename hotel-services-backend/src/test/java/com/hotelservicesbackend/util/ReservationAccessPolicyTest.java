package com.hotelservicesbackend.util;

import com.hotelservicesbackend.entity.Reservation;
import com.hotelservicesbackend.entity.enums.StatutReservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationAccessPolicyTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    @Test
    void accepteUniquementUnSejourDansSaFenetreActive() {
        Reservation reservation = reservation(StatutReservation.EN_COURS,
                TODAY.minusDays(1), TODAY.plusDays(1));

        assertTrue(ReservationAccessPolicy.isActive(reservation, TODAY));
        assertTrue(ReservationAccessPolicy.hasActiveReservation(List.of(reservation), TODAY));
    }

    @Test
    void refuseUnSejourFuturPasseOuAnnule() {
        assertFalse(ReservationAccessPolicy.isActive(
                reservation(StatutReservation.CONFIRMEE, TODAY.plusDays(1), TODAY.plusDays(4)), TODAY));
        assertFalse(ReservationAccessPolicy.isActive(
                reservation(StatutReservation.TERMINEE, TODAY.minusDays(4), TODAY.minusDays(1)), TODAY));
        assertFalse(ReservationAccessPolicy.isActive(
                reservation(StatutReservation.ANNULEE, TODAY.minusDays(1), TODAY.plusDays(1)), TODAY));
    }

    private Reservation reservation(StatutReservation status, LocalDate start, LocalDate end) {
        Reservation reservation = new Reservation();
        reservation.setStatut(status);
        reservation.setDateDebut(start);
        reservation.setDateFin(end);
        return reservation;
    }
}
