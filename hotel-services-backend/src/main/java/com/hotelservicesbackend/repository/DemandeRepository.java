package com.hotelservicesbackend.repository;

import com.hotelservicesbackend.entity.Demande;
import com.hotelservicesbackend.entity.enums.StatutDemande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DemandeRepository extends JpaRepository<Demande, Long> {
    @org.springframework.data.jpa.repository.Query("select d.idDemande from Demande d where d.statut in :statuts")
    List<Long> findIdsPourSuivi(Collection<StatutDemande> statuts);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select d from Demande d where d.idDemande = :id")
    Optional<Demande> verrouillerPourSuivi(Long id);
    Optional<Demande> findByReferenceDemande(String referenceDemande);
    List<Demande> findByClient_IdUtilisateurOrderByDateCreationDescIdDemandeDesc(Long idClient);
    boolean existsByClient_IdUtilisateur(Long idClient);
    List<Demande> findByService_IdService(Long idService);
    List<Demande> findByStatut(StatutDemande statut);

    List<Demande> findByEmployeAssigne_IdUtilisateur(Long idEmploye);
    List<Demande> findByService_Departement_IdDepartement(Long idDepartement);
    List<Demande> findByService_Departement_IdDepartementAndEmployeAssigneIsNullAndService_NecessiteSupervisionFalse(Long idDepartement);
    long countByEmployeAssigne_IdUtilisateurAndStatutIn(Long idEmploye, Collection<StatutDemande> statuts);
}
