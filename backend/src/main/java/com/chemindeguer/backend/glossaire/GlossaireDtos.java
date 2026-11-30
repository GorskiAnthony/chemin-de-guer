package com.chemindeguer.backend.glossaire;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class GlossaireDtos {
    private GlossaireDtos() {
    }

    public record TermeRequest(
            @NotBlank @Size(max = 80) String terme,
            @Size(max = 80) String termeHebreu,
            @NotBlank @Size(max = 20_000) String definition) {
    }

    public record TermeResponse(Long id, String terme, String termeHebreu, String slug, String definition) {
        static TermeResponse from(TermeGlossaire t) {
            return new TermeResponse(t.getId(), t.getTerme(), t.getTermeHebreu(), t.getSlug(), t.getDefinition());
        }
    }
}
