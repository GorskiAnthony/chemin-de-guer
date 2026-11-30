package com.chemindeguer.backend.parcours;

import com.chemindeguer.backend.parcours.EtapeDtos.EtapeRequest;
import com.chemindeguer.backend.parcours.EtapeDtos.EtapeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EtapeService {

    private final EtapeRepository repository;

    public EtapeService(EtapeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<EtapeResponse> findAll() {
        return repository.findAllByOrderByPositionAsc().stream().map(EtapeResponse::from).toList();
    }

    @Transactional
    public EtapeResponse create(EtapeRequest request) {
        var etape = new EtapeParcours();
        etape.setTitre(request.titre().trim());
        etape.setDescription(blankToNull(request.description()));
        etape.setStatut(request.statut());
        etape.setPosition(request.position() != null ? request.position() : nextPosition());
        return EtapeResponse.from(repository.save(etape));
    }

    @Transactional
    public EtapeResponse update(Long id, EtapeRequest request) {
        var etape = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Étape non trouvée"));
        etape.setTitre(request.titre().trim());
        etape.setDescription(blankToNull(request.description()));
        etape.setStatut(request.statut());
        if (request.position() != null) {
            etape.setPosition(request.position());
        }
        return EtapeResponse.from(etape);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Étape non trouvée");
        }
        repository.deleteById(id);
    }

    private int nextPosition() {
        return repository.findAllByOrderByPositionAsc().stream()
                .map(EtapeParcours::getPosition)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
