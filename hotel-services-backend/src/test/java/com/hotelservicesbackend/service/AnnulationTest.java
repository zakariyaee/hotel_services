package com.hotelservicesbackend.service;

import com.hotelservicesbackend.entity.Demande;
import com.hotelservicesbackend.entity.Service;
import com.hotelservicesbackend.entity.enums.StatutDemande;
import java.time.LocalDateTime;
import com.hotelservicesbackend.util.HotelTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AnnulationTest {
    @Test void conserveLeDelaiEtFermeALaPriseEnChargeOuALaSecondeLimite() {
        Service service = new Service();
        service.setDelaiAnnulationMinutes(5);
        Demande d = new Demande();
        d.setService(service);
        d.setDateCreation(LocalDateTime.of(2026, 11, 25, 10, 0));
        d.prePersist();
        var fin = d.getDateCreation().atZone(HotelTime.ZONE_ID).toInstant().plusSeconds(300);
        service.setDelaiAnnulationMinutes(10);
        assertEquals(fin, d.getLimiteAnnulation());
        d.setStatut(StatutDemande.EN_ATTENTE);
        assertTrue(d.annulableA(fin.minusSeconds(1)));
        assertFalse(d.annulableA(fin));
        d.setStatut(StatutDemande.PRISE_EN_CHARGE);
        assertFalse(d.annulableA(fin.minusSeconds(1)));
        d.setStatut(StatutDemande.EN_COURS);
        assertFalse(d.annulableA(fin.minusSeconds(1)));
    }
}
