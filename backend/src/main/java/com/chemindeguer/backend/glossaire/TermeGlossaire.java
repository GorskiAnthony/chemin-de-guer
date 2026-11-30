package com.chemindeguer.backend.glossaire;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Terme hébreu ou technique du judaïsme, avec sa définition (issue #27). */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class TermeGlossaire {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String terme;

    @Column(length = 80)
    private String termeHebreu;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String definition;
}
