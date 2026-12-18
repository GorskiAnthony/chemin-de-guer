package com.chemindeguer.backend.comment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Query("SELECT c FROM Comment c WHERE c.article.id = :articleId AND c.statut = 'APPROVED' ORDER BY c.createdAt ASC")
    List<Comment> findApprovedByArticle(Long articleId);

    long countByStatut(StatutCommentaire statut);

    @Query("SELECT c FROM Comment c JOIN FETCH c.article ORDER BY c.createdAt DESC")
    List<Comment> findAllWithArticle();

    /** Nombre de commentaires approuvés par article, en une seule requête (évite le N+1 sur les listes). */
    @Query("SELECT c.article.id AS articleId, COUNT(c) AS total FROM Comment c WHERE c.article.id IN :articleIds AND c.statut = 'APPROVED' GROUP BY c.article.id")
    List<ArticleCommentCount> countApprovedByArticleIds(List<Long> articleIds);

    interface ArticleCommentCount {
        Long getArticleId();
        long getTotal();
    }
}
