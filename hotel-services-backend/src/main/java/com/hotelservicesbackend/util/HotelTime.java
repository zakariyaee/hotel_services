package com.hotelservicesbackend.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/** Horloge officielle de l'application, alignée sur le fuseau de l'hôtel. */
public final class HotelTime {

    public static final ZoneId ZONE_ID = resolveZone();

    private HotelTime() {
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE_ID);
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZONE_ID);
    }

    public static LocalTime currentTime() {
        return LocalTime.now(ZONE_ID);
    }

    private static ZoneId resolveZone() {
        String configured = System.getenv().getOrDefault("APP_TIMEZONE", "Africa/Casablanca");
        try {
            return ZoneId.of(configured);
        } catch (Exception ignored) {
            return ZoneId.of("Africa/Casablanca");
        }
    }
}
