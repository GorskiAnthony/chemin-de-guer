package com.chemindeguer.backend.article;

import com.chemindeguer.backend.comment.Comment;
import com.chemindeguer.backend.comment.CommentRepository;
import com.chemindeguer.backend.comment.StatutCommentaire;
import com.chemindeguer.backend.user.Role;
import com.chemindeguer.backend.user.UserRepository;
import com.chemindeguer.backend.user.Utilisateur;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Vérifie le comptage des commentaires approuvés exposé par ArticleResponse (issue commentCount). */
@SpringBootTest
@Transactional
class ArticleServiceCommentCountTest {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private ArticleRepository articleRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void comptabiliseUniquementLesCommentairesApprouves() {
        var auteur = userRepository.save(creerUtilisateur());
        var avecCommentaires = articleRepository.save(creerArticlePublie(auteur));
        var sansCommentaire = articleRepository.save(creerArticlePublie(auteur));

        commentRepository.save(creerCommentaire(avecCommentaires, StatutCommentaire.APPROVED));
        commentRepository.save(creerCommentaire(avecCommentaires, StatutCommentaire.APPROVED));
        commentRepository.save(creerCommentaire(avecCommentaires, StatutCommentaire.PENDING));

        List<ArticleResponse> resultats = articleService.searchPublished(null, null);

        assertEquals(2, compte(resultats, avecCommentaires.getId()));
        assertEquals(0, compte(resultats, sansCommentaire.getId()));
    }

    @Test
    void laFicheDetailleeExposeAussiLeCompte() {
        var auteur = userRepository.save(creerUtilisateur());
        var article = articleRepository.save(creerArticlePublie(auteur));
        commentRepository.save(creerCommentaire(article, StatutCommentaire.APPROVED));

        ArticleResponse reponse = articleService.findPublishedByKey(article.getSlug());

        assertEquals(1, reponse.commentCount());
    }

    private static long compte(List<ArticleResponse> reponses, Long articleId) {
        return reponses.stream().filter(r -> r.id().equals(articleId)).findFirst().orElseThrow().commentCount();
    }

    private static Utilisateur creerUtilisateur() {
        var u = new Utilisateur();
        u.setEmail("auteur-" + UUID.randomUUID() + "@test.local");
        u.setPassword("hash");
        u.setRole(Role.ADMIN);
        return u;
    }

    private static Article creerArticlePublie(Utilisateur auteur) {
        var a = new Article("Titre de test", "Contenu de test.", auteur);
        Instant now = Instant.now();
        a.setSlug("article-test-" + UUID.randomUUID());
        a.setCreatedAt(now);
        a.setUpdatedAt(now);
        a.setPublishedAt(now.minusSeconds(60));
        a.setStatut(StatutArticle.PUBLISHED);
        return a;
    }

    private static Comment creerCommentaire(Article article, StatutCommentaire statut) {
        var c = new Comment();
        c.setArticle(article);
        c.setAuthorName("Testeur");
        c.setContent("Commentaire de test.");
        c.setCreatedAt(Instant.now());
        c.setStatut(statut);
        return c;
    }
}
