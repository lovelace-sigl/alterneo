package fr.eseo.sigl.alterneo.projets.projet.service;

import fr.eseo.sigl.alterneo.projets.projet.Projet;
import fr.eseo.sigl.alterneo.projets.projet.ProjetRequest;
import fr.eseo.sigl.alterneo.projets.projet.ProjetResponse;
import fr.eseo.sigl.alterneo.projets.projet.repository.ProjetRepository;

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
}