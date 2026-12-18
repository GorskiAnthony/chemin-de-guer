package com.chemindeguer.backend.article;

import com.chemindeguer.backend.comment.CommentRepository;
import com.chemindeguer.backend.common.Publication;
import com.chemindeguer.backend.common.Slugs;
import com.chemindeguer.backend.settings.SettingsService;
import com.chemindeguer.backend.tag.Tag;
import com.chemindeguer.backend.tag.TagRepository;
import com.chemindeguer.backend.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final SettingsService settings;

    public ArticleService(ArticleRepository articleRepository, TagRepository tagRepository, UserRepository userRepository,
                          CommentRepository commentRepository, SettingsService settings) {
        this.articleRepository = articleRepository;
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.settings = settings;
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request, String authorEmail) {
        var author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new NoSuchElementException("Utilisateur non trouvé"));
        var article = new Article(request.title().trim(), request.content(), author);
        Instant now = Instant.now();
        article.setDescription(blankToNull(request.description()));
        article.setCreatedAt(now);
        article.setUpdatedAt(now);
        article.setSlug(uniqueSlug(request.slug() == null || request.slug().isBlank() ? request.title() : request.slug(), null));
        article.setSerie(blankToNull(request.serie()));
        article.setOrdreSerie(request.ordreSerie());
        applyStatut(article, request.statut(), request.publishedAt(), request.confirmRedate());
        article.setCommentsOpen(request.commentsOpen() == null ? Boolean.TRUE : request.commentsOpen());
        article.setTags(resolveTags(request.tagIds()));
        return ArticleResponse.from(articleRepository.save(article));
    }

    @Transactional
    public ArticleResponse update(Long id, ArticleRequest request) {
        var article = articleRepository.findByIdWithAuthor(id)
                .orElseThrow(() -> new NoSuchElementException("Article non trouvé"));
        article.setTitle(request.title().trim());
        article.setContent(request.content());
        article.setDescription(blankToNull(request.description()));
        article.setUpdatedAt(Instant.now());
        // Le slug ne change pas avec le titre (les liens existants restent valides) : uniquement s'il est modifié explicitement
        if (request.slug() != null && !request.slug().isBlank() && !request.slug().equals(article.getSlug())) {
            article.setSlug(uniqueSlug(request.slug(), article.getId()));
        } else if (article.getSlug() == null) {
            article.setSlug(uniqueSlug(request.title(), article.getId()));
        }
        article.setSerie(blankToNull(request.serie()));
        article.setOrdreSerie(request.ordreSerie());
        applyStatut(article, request.statut(), request.publishedAt(), request.confirmRedate());
        if (request.commentsOpen() != null) {
            article.setCommentsOpen(request.commentsOpen());
        }
        article.setTags(resolveTags(request.tagIds()));
        return ArticleResponse.from(article);
    }

    @Transactional
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new NoSuchElementException("Article non trouvé");
        }
        articleRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public ArticleResponse findById(Long id) {
        return articleRepository.findByIdWithAuthor(id).map(ArticleResponse::from)
                .orElseThrow(() -> new NoSuchElementException("Article non trouvé"));
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> findAll() {
        return articleRepository.findAllWithAuthor().stream().map(ArticleResponse::from).toList();
    }

    /** Accepte un slug, ou un identifiant numérique (anciens liens /articles/1). */
    @Transactional(readOnly = true)
    public ArticleResponse findPublishedByKey(String key) {
        var found = key.matches("\\d{1,18}")
                ? articleRepository.findPublishedById(Long.parseLong(key))
                : articleRepository.findPublishedBySlug(key);
        boolean globalOpen = settings.commentsEnabled();
        return found.map(a -> ArticleResponse.from(a).publicView().withCommentsOpen(a.commentsAllowed() && globalOpen)
                        .withCommentCount(commentRepository.countApprovedByArticleIds(List.of(a.getId())).stream()
                                .findFirst().map(CommentRepository.ArticleCommentCount::getTotal).orElse(0L)))
                .orElseThrow(() -> new NoSuchElementException("Article non trouvé"));
    }

    /** Renseigne le slug des articles créés avant son introduction. */
    @Transactional
    public int backfillSlugs() {
        var missing = articleRepository.findAllBySlugIsNull();
        missing.forEach(a -> a.setSlug(uniqueSlug(a.getTitle(), a.getId())));
        return missing.size();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private String uniqueSlug(String text, Long selfId) {
        String base = Slugs.forArticle(text);
        String candidate = base;
        int i = 2;
        while (articleRepository.findBySlug(candidate).filter(a -> !a.getId().equals(selfId)).isPresent()) {
            String suffix = "-" + i++;
            candidate = (base.length() + suffix.length() > 100 ? base.substring(0, 100 - suffix.length()) : base) + suffix;
        }
        return candidate;
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> searchPublished(String tagSlug, String query) {
        String like = toLikePattern(query);
        List<Article> found = (tagSlug == null || tagSlug.isBlank())
                ? articleRepository.searchPublished(like)
                : articleRepository.searchPublishedByTag(tagSlug, like);
        return withCommentCounts(found);
    }

    /** Articles publiés liés : même tag, hors article courant (issue #29). */
    @Transactional(readOnly = true)
    public List<ArticleResponse> related(Long id) {
        var current = articleRepository.findPublishedById(id)
                .orElseThrow(() -> new NoSuchElementException("Article non trouvé"));
        Set<Long> seen = new HashSet<>();
        seen.add(id);
        List<Article> found = current.getTags().stream()
                .flatMap(t -> articleRepository.searchPublishedByTag(t.getSlug(), "%").stream())
                .filter(a -> seen.add(a.getId()))
                .limit(3)
                .toList();
        return withCommentCounts(found);
    }

    /** Articles publiés de la même série, dans l'ordre de lecture (issue #25). */
    @Transactional(readOnly = true)
    public List<ArticleResponse> serie(Long id) {
        var current = articleRepository.findPublishedById(id)
                .orElseThrow(() -> new NoSuchElementException("Article non trouvé"));
        if (current.getSerie() == null) {
            return List.of();
        }
        return withCommentCounts(articleRepository.findPublishedBySerie(current.getSerie()));
    }

    /** Construit les réponses résumées avec leur nombre de commentaires, en une seule requête groupée. */
    private List<ArticleResponse> withCommentCounts(List<Article> articles) {
        if (articles.isEmpty()) {
            return List.of();
        }
        Map<Long, Long> counts = commentRepository.countApprovedByArticleIds(articles.stream().map(Article::getId).toList())
                .stream().collect(Collectors.toMap(CommentRepository.ArticleCommentCount::getArticleId, CommentRepository.ArticleCommentCount::getTotal));
        return articles.stream()
                .map(a -> ArticleResponse.from(a).summary().withCommentCount(counts.getOrDefault(a.getId(), 0L)))
                .toList();
    }

    static String toLikePattern(String query) {
        if (query == null || query.isBlank()) {
            return "%";
        }
        String escaped = query.trim().toLowerCase()
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private void applyStatut(Article article, StatutArticle requested, Instant requestedPublishedAt, Boolean confirmRedate) {
        StatutArticle statut = requested == null ? StatutArticle.DRAFT : requested;
        article.setPublishedAt(Publication.resolve(article.getPublishedAt(), requestedPublishedAt, statut, Boolean.TRUE.equals(confirmRedate)));
        article.setStatut(statut);
    }

    private Set<Tag> resolveTags(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(tagRepository.findAllById(tagIds));
    }
}
