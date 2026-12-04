package com.chemindeguer.backend.glossaire;

import com.chemindeguer.backend.glossaire.GlossaireDtos.TermeRequest;
import com.chemindeguer.backend.glossaire.GlossaireDtos.TermeResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API d'administration du glossaire (authentification requise). */
@RestController
@RequestMapping("/api/glossaire")
public class GlossaireController {

    private final GlossaireService service;

    public GlossaireController(GlossaireService service) {
        this.service = service;
    }

    @GetMapping
    public List<TermeResponse> findAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TermeResponse create(@Valid @RequestBody TermeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public TermeResponse update(@PathVariable Long id, @Valid @RequestBody TermeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
