package fr.eseo.sigl.alterneo.projets.projet;

public record ChangerVisibiliteRequest(String visibilite) {

    public Visibilite valider() {
        for (Visibilite valeur : Visibilite.values()) {
            if (valeur.name().equals(visibilite)) {
                return valeur;
            }
        }
        throw new IllegalArgumentException(
                "Visibilité attendue : PUBLIC_INTERNE, RESTREINT ou CONFIDENTIEL");
    }
}