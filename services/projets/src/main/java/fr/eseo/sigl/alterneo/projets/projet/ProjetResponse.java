package fr.eseo.sigl.alterneo.projets.projet;

import java.time.LocalDate;
import java.util.UUID;

public record ProjetResponse(
        UUID id,
        String nom,
        String description,
        String client,
        LocalDate dateDebut,
        LocalDate dateFin,
        String cpId,
        Visibilite visibilite
) {

    public static ProjetResponse from(Projet projet) {
        return new ProjetResponse(
                projet.getId(),
                projet.getNom(),
                projet.getDescription(),
                projet.getClient(),
                projet.getDateDebut(),
                projet.getDateFin(),
                projet.getCpId(),
                projet.getVisibilite()
        );
    }
}