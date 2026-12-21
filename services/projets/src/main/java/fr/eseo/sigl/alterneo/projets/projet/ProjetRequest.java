package fr.eseo.sigl.alterneo.projets.projet;

import java.time.LocalDate;

public record ProjetRequest(
        String nom,
        String description,
        String client,
        LocalDate dateDebut,
        LocalDate dateFin
) {

    public void valider() {
        obligatoire(nom, "nom", 150);
        obligatoire(client, "client", 150);

        if (description != null && description.strip().length() > 2000) {
            throw new IllegalArgumentException("Le champ description ne doit pas dépasser 2000 caractères");
        }
        if (dateDebut == null) {
            throw new IllegalArgumentException("Le champ dateDebut est obligatoire");
        }
        if (dateFin == null) {
            throw new IllegalArgumentException("Le champ dateFin est obligatoire");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être postérieure ou égale à la date de début");
        }
    }

    private static void obligatoire(String valeur, String champ, int max) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Le champ " + champ + " est obligatoire");
        }
        if (valeur.strip().length() > max) {
            throw new IllegalArgumentException("Le champ " + champ + " ne doit pas dépasser " + max + " caractères");
        }
    }
}