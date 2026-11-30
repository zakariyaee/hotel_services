package com.hotelservicesbackend.repository;

import com.hotelservicesbackend.entity.EmployeCompetence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeCompetenceRepository extends JpaRepository<EmployeCompetence, Long> {
    List<EmployeCompetence> findByEmploye_IdUtilisateur(Long idEmploye);
    Optional<EmployeCompetence> findByEmploye_IdUtilisateurAndCompetence_IdCompetence(Long idEmploye, Long idCompetence);
    boolean existsByCompetence_IdCompetence(Long idCompetence);
}
