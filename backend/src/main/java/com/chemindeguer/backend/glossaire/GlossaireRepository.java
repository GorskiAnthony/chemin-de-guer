package com.chemindeguer.backend.glossaire;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GlossaireRepository extends JpaRepository<TermeGlossaire, Long> {
    List<TermeGlossaire> findAllByOrderByTermeAsc();

    Optional<TermeGlossaire> findBySlug(String slug);
}
