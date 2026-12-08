package com.hotelservicesbackend.util;

import com.hotelservicesbackend.entity.Reservation;
import com.hotelservicesbackend.entity.enums.StatutReservation;

import java.time.LocalDate;
import java.util.Collection;

/** Règle unique pour déterminer si un séjour autorise l'accès client. */
public final class ReservationAccessPolicy {

    private ReservationAccessPolicy() {
    }

    public static boolean isActive(Reservation reservation, LocalDate date) {
        if (reservation == null || date == null) {
            return false;
        }

        boolean statusAllowsAccess = reservation.getStatut() == StatutReservation.CONFIRMEE
                || reservation.getStatut() == StatutReservation.EN_COURS;

        return statusAllowsAccess
                && reservation.getDateDebut() != null
                && reservation.getDateFin() != null
                && !date.isBefore(reservation.getDateDebut())
                && !date.isAfter(reservation.getDateFin());
    }

    public static boolean hasActiveReservation(Collection<Reservation> reservations, LocalDate date) {
        return reservations != null && reservations.stream().anyMatch(reservation -> isActive(reservation, date));
    }

    public static String accessRefusalMessage(Reservation reservation, LocalDate date) {
        if (reservation == null) {
            return "Aucune réservation associée à ce compte.";
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return "Cette réservation a été annulée.";
        }
        if (reservation.getStatut() == StatutReservation.TERMINEE
                || (reservation.getDateFin() != null && date.isAfter(reservation.getDateFin()))) {
            return "Votre séjour est terminé. L'accès client n'est plus disponible.";
        }
        if (reservation.getDateDebut() != null && date.isBefore(reservation.getDateDebut())) {
            return "Votre séjour n'a pas encore commencé. L'accès sera disponible à partir du "
                    + reservation.getDateDebut() + ".";
        }
        return "Cette réservation n'est pas active. L'accès client est temporairement indisponible.";
    }
}
