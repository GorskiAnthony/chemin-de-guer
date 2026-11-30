package com.chemindeguer.backend.fete;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FeteRepository extends JpaRepository<FeteSummary, Long> {
    Optional<FeteSummary> findBySlug(String slug);

    @Query("SELECT f FROM FeteSummary f WHERE f.slug = :slug AND f.statut = 'PUBLISHED' AND f.publishedAt <= CURRENT_TIMESTAMP")
    Optional<FeteSummary> findPublishedBySlug(@Param("slug") String slug);

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM FeteSummary f WHERE f.slug = :slug AND f.statut = 'PUBLISHED' AND f.publishedAt <= CURRENT_TIMESTAMP")
    boolean existsPublishedBySlug(@Param("slug") String slug);

    @Query("SELECT f FROM FeteSummary f WHERE f.statut = 'PUBLISHED' AND f.publishedAt <= CURRENT_TIMESTAMP ORDER BY f.position ASC, f.name ASC")
    List<FeteSummary> findAllPublished();

    List<FeteSummary> findAllByOrderByPositionAscNameAsc();
}
