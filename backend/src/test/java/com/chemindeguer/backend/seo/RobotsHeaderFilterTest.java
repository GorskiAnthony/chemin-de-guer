package com.chemindeguer.backend.seo;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Le noindex de /admin et /api vient de nginx (toujours actif, voir frontend/nginx.conf), pas de ce filtre :
 * il ne doit donc jamais s'en mêler, ni quand le site est indexable, ni quand il ne l'est pas.
 */
class RobotsHeaderFilterTest {
    private static boolean shouldNotFilter(boolean indexable, String uri) throws Exception {
        var site = new SiteProperties("https://exemple.fr", "Site", "Desc", "Auteur", "https://auteur.fr", indexable);
        var filter = new RobotsHeaderFilter(site);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn(uri);
        return filter.shouldNotFilter(request);
    }

    @Test
    void quandLeSiteEstIndexableLeFiltreNeSOccupeDAucuneAdresse() throws Exception {
        for (String uri : new String[]{"/", "/articles/mon-article", "/admin", "/admin/login", "/api/articles", "/api/seo/page"}) {
            assertTrue(shouldNotFilter(true, uri), uri);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/seo/page", "/api/og/articles/mon-article.png", "/api/sitemap.xml", "/api/rss.xml", "/api/llms.txt", "/api/llms-full.txt"})
    void quandLeSiteNEstPasIndexableLeFiltreAjouteNoindexSurLesPagesEtFichiersSeo(String uri) throws Exception {
        assertFalse(shouldNotFilter(false, uri), uri);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/admin", "/admin/login", "/api/articles", "/api/comments"})
    void quandLeSiteNEstPasIndexableLeFiltreLaisseAdminEtApiANginx(String uri) throws Exception {
        // nginx ajoute déjà noindex sur /admin et /api, quel que soit SITE_INDEXABLE (map $robots_tag) :
        // le backend ne doit pas essayer de le refaire.
        assertTrue(shouldNotFilter(false, uri), uri);
    }
}
