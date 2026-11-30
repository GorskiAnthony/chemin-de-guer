package com.chemindeguer.backend.glossaire;

import com.chemindeguer.backend.common.Slugs;
import com.chemindeguer.backend.glossaire.GlossaireDtos.TermeRequest;
import com.chemindeguer.backend.glossaire.GlossaireDtos.TermeResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class GlossaireService {

    private final GlossaireRepository repository;

    public GlossaireService(GlossaireRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TermeResponse> findAll() {
        return repository.findAllByOrderByTermeAsc().stream().map(TermeResponse::from).toList();
    }

    @Transactional
    public TermeResponse create(TermeRequest request) {
        var t = new TermeGlossaire();
        return save(t, request);
    }

    @Transactional
    public TermeResponse update(Long id, TermeRequest request) {
        var t = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Terme non trouvé"));
        return save(t, request);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Terme non trouvé");
        }
        repository.deleteById(id);
    }

    private TermeResponse save(TermeGlossaire t, TermeRequest r) {
        String slug = Slugs.of(r.terme());
        repository.findBySlug(slug).filter(other -> !other.getId().equals(t.getId())).ifPresent(other -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce terme existe déjà");
        });
        t.setTerme(r.terme().trim());
        t.setTermeHebreu(r.termeHebreu() == null || r.termeHebreu().isBlank() ? null : r.termeHebreu().trim());
        t.setSlug(slug);
        t.setDefinition(r.definition());
        return TermeResponse.from(repository.save(t));
    }
}
