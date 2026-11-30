package com.chemindeguer.backend.glossaire;

import com.chemindeguer.backend.glossaire.GlossaireDtos.TermeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API publique : le glossaire, par ordre alphabétique. */
@RestController
@RequestMapping("/api/public/glossaire")
public class PublicGlossaireController {

    private final GlossaireService service;

    public PublicGlossaireController(GlossaireService service) {
        this.service = service;
    }

    @GetMapping
    public List<TermeResponse> findAll() {
        return service.findAll();
    }
}
