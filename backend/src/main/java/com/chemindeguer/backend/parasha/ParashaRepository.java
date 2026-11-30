package com.chemindeguer.backend.parasha;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParashaRepository extends JpaRepository<ParashaSummary, Long> {
    Optional<ParashaSummary> findBySlug(String slug);

    @Query("SELECT p FROM ParashaSummary p WHERE p.slug = :slug AND p.statut = 'PUBLISHED' AND p.publishedAt <= CURRENT_TIMESTAMP")
    Optional<ParashaSummary> findPublishedBySlug(@Param("slug") String slug);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM ParashaSummary p WHERE p.slug = :slug AND p.statut = 'PUBLISHED' AND p.publishedAt <= CURRENT_TIMESTAMP")
    boolean existsPublishedBySlug(@Param("slug") String slug);

    @Query("SELECT p FROM ParashaSummary p WHERE p.statut = 'PUBLISHED' AND p.publishedAt <= CURRENT_TIMESTAMP ORDER BY p.position ASC")
    List<ParashaSummary> findAllPublished();

    List<ParashaSummary> findAllByOrderByPositionAsc();
}
