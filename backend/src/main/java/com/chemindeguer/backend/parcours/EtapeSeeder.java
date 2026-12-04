package com.chemindeguer.backend.parcours;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Au premier démarrage, propose une frise par défaut basée sur le parcours de conversion du
 * Consistoire (candidature, tutorat, formation, examens, Beth Din, finalisation). À adapter
 * ensuite depuis l'administration : statuts, intitulés et étapes supplémentaires.
 */
@Component
public class EtapeSeeder implements ApplicationRunner {

    private final EtapeRepository repository;

    public EtapeSeeder(EtapeRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        int position = 1;
        for (String[] etape : DEFAULTS) {
            var e = new EtapeParcours();
            e.setTitre(etape[0]);
            e.setDescription(etape[1]);
            e.setStatut(StatutEtape.A_VENIR);
            e.setPosition(position++);
            repository.save(e);
        }
    }

    private static final String[][] DEFAULTS = {
            {"Candidature", "Lettre de motivation manuscrite envoyée au service des conversions."},
            {"Orientation et tutorat", "Entretiens d'orientation, puis recherche d'un rabbin tuteur qui suit la démarche."},
            {"Formation", "Apprentissage de l'hébreu, des bénédictions et de la pratique, avec une participation régulière à la vie communautaire."},
            {"Examen écrit", "Évaluation des connaissances acquises pendant la formation, au siège du Consistoire."},
            {"Entretien devant le Beth Din", "Audition par un tribunal rabbinique de trois rabbins, sur les connaissances et la motivation profonde."},
            {"Finalisation", "Immersion au mikvé et délivrance de l'attestation de conversion."},
    };
}
