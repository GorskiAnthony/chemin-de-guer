package com.chemindeguer.backend.common;

import com.chemindeguer.backend.article.StatutArticle;

import java.time.Instant;

/** Date de parution d'un article, d'une fête ou d'une paracha : programmable, figée une fois atteinte. */
public final class Publication {
    private Publication() {
    }

    /**
     * Détermine la date de parution à appliquer. Tant que le contenu n'est pas publié, la date n'est pas touchée.
     * Une fois publié : si aucune date n'existe encore, elle est fixée (à celle demandée, sinon maintenant) ;
     * si une date future existe déjà (programmée mais pas encore atteinte), elle peut être reprogrammée ;
     * une fois la date atteinte, elle ne change plus jamais, quelle que soit la demande.
     */
    public static Instant resolve(Instant current, Instant requested, StatutArticle statut) {
        if (statut != StatutArticle.PUBLISHED) {
            return current;
        }
        if (current != null && !current.isAfter(Instant.now())) {
            return current;
        }
        return requested != null ? requested : Instant.now();
    }
}
