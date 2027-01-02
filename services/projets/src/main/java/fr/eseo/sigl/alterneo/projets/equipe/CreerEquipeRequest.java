package fr.eseo.sigl.alterneo.projets.equipe;

public record CreerEquipeRequest(String nom) {

    public String valider() {
        if (nom == null || nom.isBlank() || nom.strip().length() > 150) {
            throw new IllegalArgumentException("Le nom est obligatoire (150 caractères maximum)");
        }
        return nom.strip();
    }
}