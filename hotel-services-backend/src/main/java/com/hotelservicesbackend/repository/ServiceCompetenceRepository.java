package com.hotelservicesbackend.repository;

import com.hotelservicesbackend.entity.ServiceCompetence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceCompetenceRepository extends JpaRepository<ServiceCompetence, Long> {
    List<ServiceCompetence> findByService_IdService(Long idService);
    Optional<ServiceCompetence> findByService_IdServiceAndCompetence_IdCompetence(Long idService, Long idCompetence);
}
