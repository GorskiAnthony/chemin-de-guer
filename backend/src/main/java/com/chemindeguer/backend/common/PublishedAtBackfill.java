package com.chemindeguer.backend.common;

import com.chemindeguer.backend.article.Article;
import com.chemindeguer.backend.article.ArticleRepository;
import com.chemindeguer.backend.article.StatutArticle;
import com.chemindeguer.backend.fete.FeteRepository;
import com.chemindeguer.backend.fete.FeteSummary;
import com.chemindeguer.backend.parasha.ParashaRepository;
import com.chemindeguer.backend.parasha.ParashaSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Avant la programmation de la parution, les contenus publiés n'avaient pas de date de parution
 * propre. Comme les pages et API publiques filtrent désormais sur cette date, un contenu déjà
 * publié mais sans date resterait invisible (et une réédition la remplacerait silencieusement par
 * la date du jour). On la renseigne une fois pour toutes, à la date de création.
 */
@Component
public class PublishedAtBackfill implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(PublishedAtBackfill.class);

    private final ArticleRepository articles;
    private final FeteRepository fetes;
    private final ParashaRepository parashot;
    private final TransactionTemplate tx;

    public PublishedAtBackfill(ArticleRepository articles, FeteRepository fetes, ParashaRepository parashot, TransactionTemplate tx) {
        this.articles = articles;
        this.fetes = fetes;
        this.parashot = parashot;
        this.tx = tx;
    }

    @Override
    public void run(ApplicationArguments args) {
        Integer updated = tx.execute(status -> {
            int n = 0;
            for (Article a : articles.findAll()) {
                if (a.getStatut() == StatutArticle.PUBLISHED && a.getPublishedAt() == null) {
                    a.setPublishedAt(a.getCreatedAt());
                    n++;
                }
            }
            for (FeteSummary f : fetes.findAll()) {
                if (f.getStatut() == StatutArticle.PUBLISHED && f.getPublishedAt() == null) {
                    f.setPublishedAt(f.getCreatedAt());
                    n++;
                }
            }
            for (ParashaSummary p : parashot.findAll()) {
                if (p.getStatut() == StatutArticle.PUBLISHED && p.getPublishedAt() == null) {
                    p.setPublishedAt(p.getCreatedAt());
                    n++;
                }
            }
            return n;
        });
        if (updated != null && updated > 0) {
            log.info("Date de parution renseignée pour {} contenu(s) publié(s) avant la programmation de la parution.", updated);
        }
    }
}
