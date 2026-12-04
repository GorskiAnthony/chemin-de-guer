package com.chemindeguer.backend.parcours;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Étape de la frise du parcours de conversion (issue #28), affichée sur l'accueil. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class EtapeParcours {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutEtape statut;

    /** Ordre d'affichage sur la frise, du début à la fin du parcours. */
    @Column(nullable = false)
    private Integer position;
}
