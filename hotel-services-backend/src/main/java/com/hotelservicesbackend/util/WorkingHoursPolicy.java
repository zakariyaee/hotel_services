package com.hotelservicesbackend.util;

import java.time.LocalDateTime;
import java.time.LocalTime;

/** Vérification uniforme des horaires de travail, y compris les gardes de nuit. */
public final class WorkingHoursPolicy {

    private WorkingHoursPolicy() {
    }

    public static boolean isWithin(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return isWithin(startDateTime, endDateTime, HotelTime.currentTime());
    }

    static boolean isWithin(LocalDateTime startDateTime, LocalDateTime endDateTime, LocalTime now) {
        if (startDateTime == null || endDateTime == null) {
            return true;
        }

        LocalTime start = startDateTime.toLocalTime();
        LocalTime end = endDateTime.toLocalTime();

        // Même heure de début et de fin : plage ouverte 24h/24.
        if (start.equals(end)) {
            return true;
        }

        // Horaire classique (ex. 08:00–16:00).
        if (start.isBefore(end)) {
            return !now.isBefore(start) && !now.isAfter(end);
        }

        // Garde qui traverse minuit (ex. 22:00–06:00).
        return !now.isBefore(start) || !now.isAfter(end);
    }
}
