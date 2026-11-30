package com.chemindeguer.backend.parcours;

import com.chemindeguer.backend.parcours.EtapeDtos.EtapeRequest;
import com.chemindeguer.backend.parcours.EtapeDtos.EtapeResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API d'administration des étapes du parcours (authentification requise). */
@RestController
@RequestMapping("/api/parcours")
public class EtapeController {

    private final EtapeService service;

    public EtapeController(EtapeService service) {
        this.service = service;
    }

    @GetMapping
    public List<EtapeResponse> findAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeResponse create(@Valid @RequestBody EtapeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public EtapeResponse update(@PathVariable Long id, @Valid @RequestBody EtapeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
