package com.chemindeguer.backend.parcours;

import com.chemindeguer.backend.parcours.EtapeDtos.EtapeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API publique : la frise du parcours affichée sur l'accueil. */
@RestController
@RequestMapping("/api/public/parcours")
public class PublicEtapeController {

    private final EtapeService service;

    public PublicEtapeController(EtapeService service) {
        this.service = service;
    }

    @GetMapping
    public List<EtapeResponse> findAll() {
        return service.findAll();
    }
}
