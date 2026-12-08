package com.hotelservicesbackend.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkingHoursPolicyTest {
    @ParameterizedTest
    @CsvSource({"21:59,false", "22:00,true", "02:00,true", "06:00,true", "06:01,false"})
    void appliqueLesBornesDUnHoraireDeNuit(String heure, boolean disponible) {
        var debut = LocalDateTime.of(2026, 12, 7, 22, 0);
        var fin = debut.plusHours(8);

        assertEquals(disponible, WorkingHoursPolicy.isWithin(debut, fin, LocalTime.parse(heure)));
    }
}
