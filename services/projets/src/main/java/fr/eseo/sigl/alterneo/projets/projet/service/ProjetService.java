package fr.eseo.sigl.alterneo.projets.projet.service;

import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.projet.ChangerVisibiliteRequest;
import fr.eseo.sigl.alterneo.projets.projet.Projet;
import fr.eseo.sigl.alterneo.projets.projet.ProjetRequest;
import fr.eseo.sigl.alterneo.projets.projet.ProjetResponse;
import fr.eseo.sigl.alterneo.projets.projet.Visibilite;
import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetIntrouvableException;
import fr.eseo.sigl.alterneo.projets.projet.repository.ProjetRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class ProjetService {

    private final ProjetRepository repository;

    public ProjetService(ProjetRepository repository) {
        this.repository = repository;
    }

    public ProjetResponse creer(ProjetRequest request, String cpId) {
        request.valider();

        String description = request.description() == null || request.description().isBlank()
                ? null
                : request.description().strip();

        Projet projet = new Projet(
                request.nom().strip(),
                description,
                request.client().strip(),
                request.dateDebut(),
                request.dateFin(),
                cpId
        );

        return ProjetResponse.from(repository.save(projet));
    }

    /** C02 : seul le chef de projet responsable change la visibilité. */
    public ProjetResponse changerVisibilite(UUID id, ChangerVisibiliteRequest request, String cpId) {
        Visibilite visibilite = request.valider();

        Projet projet = repository.findById(id)
                .orElseThrow(ProjetIntrouvableException::new);

        if (!projet.getCpId().equals(cpId)) {
            throw new AccessDeniedException("Vous n'êtes pas responsable de ce projet");
        }

        projet.changerVisibilite(visibilite);
        return ProjetResponse.from(repository.save(projet));
    }
}