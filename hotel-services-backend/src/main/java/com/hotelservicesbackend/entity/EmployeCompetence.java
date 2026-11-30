package com.hotelservicesbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "employe_competence",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_employe", "id_competence"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeCompetence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEmployeCompetence;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_employe", nullable = false)
    private Employe employe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competence", nullable = false)
    private Competence competence;

    @Column(nullable = false, length = 30)
    private String niveau;

    @Column(length = 150)
    private String certification;

    private LocalDate dateExpiration;
}
