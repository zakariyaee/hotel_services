package com.hotelservicesbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "service_competence",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_service", "id_competence"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCompetence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idServiceCompetence;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_service", nullable = false)
    private Service service;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competence", nullable = false)
    private Competence competence;

    @Column(nullable = false, length = 30)
    private String niveauMinimum = "DEBUTANT";

    @Column(nullable = false)
    private boolean obligatoire = true;
}
