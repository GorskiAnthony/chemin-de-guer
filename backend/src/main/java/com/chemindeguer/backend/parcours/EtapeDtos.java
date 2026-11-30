package com.chemindeguer.backend.parcours;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class EtapeDtos {
    private EtapeDtos() {
    }

    public record EtapeRequest(
            @NotBlank @Size(max = 150) String titre,
            @Size(max = 2000) String description,
            @NotNull StatutEtape statut,
            Integer position) {
    }

    public record EtapeResponse(Long id, String titre, String description, StatutEtape statut, Integer position) {
        public static EtapeResponse from(EtapeParcours e) {
            return new EtapeResponse(e.getId(), e.getTitre(), e.getDescription(), e.getStatut(), e.getPosition());
        }
    }
}
