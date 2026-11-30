package com.hotelservicesbackend.service;

import com.hotelservicesbackend.entity.enums.StatutDemande;
import com.hotelservicesbackend.repository.DemandeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class SuiviRetards {
    static final List<StatutDemande> ACTIFS = List.of(StatutDemande.EN_ATTENTE,
            StatutDemande.PRISE_EN_CHARGE, StatutDemande.EN_COURS);
    private final DemandeRepository demandes;
    private final RealtimeNotificationService notifications;

    @Scheduled(fixedDelay = 60000)
    public void verifier() {
        for (Long id : demandes.findIdsPourSuivi(ACTIFS)) {
            try {
                notifications.verifierRetard(id);
            } catch (RuntimeException e) {
                log.error("Échec de vérification du retard pour la demande {}", id, e);
            }
        }
    }
}
