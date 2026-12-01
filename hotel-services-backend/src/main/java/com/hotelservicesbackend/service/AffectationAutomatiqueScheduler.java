package com.hotelservicesbackend.service;

import com.hotelservicesbackend.entity.enums.StatutDemande;
import com.hotelservicesbackend.repository.DemandeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/** Réessaie les demandes en attente sans agent à mesure que la disponibilité évolue. */
@Component
@Slf4j
@RequiredArgsConstructor
public class AffectationAutomatiqueScheduler {

    private final DemandeRepository demandes;
    private final DemandeService demandeService;

    @Scheduled(fixedDelayString = "${app.affectations.retry-delay-ms:30000}")
    public void reessayerDemandesEnAttente() {
        for (Long id : demandes.findIdsPourSuivi(List.of(StatutDemande.EN_ATTENTE))) {
            try {
                demandeService.reessayerAffectationAutomatique(id);
            } catch (RuntimeException e) {
                log.error("Échec de l'affectation automatique de la demande {}", id, e);
            }
        }
    }
}
