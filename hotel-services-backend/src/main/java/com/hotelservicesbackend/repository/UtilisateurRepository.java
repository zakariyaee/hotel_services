package com.hotelservicesbackend.repository;

import com.hotelservicesbackend.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    java.util.List<Utilisateur> findByRole(com.hotelservicesbackend.entity.enums.Role role);
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<Utilisateur> findByEmailAndMotDePasse(String email, String motDePasse);
}
