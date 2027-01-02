package fr.eseo.sigl.alterneo.projets.equipe;

import java.util.Set;
import java.util.regex.Pattern;

public record AjouterMembresRequest(Set<String> utilisateurIds) {

    private static final Pattern UUID_FORMAT = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    public Set<String> valider() {
        if (utilisateurIds == null || utilisateurIds.isEmpty()) {
            throw new IllegalArgumentException("Au moins un membre est obligatoire");
        }
        for (String id : utilisateurIds) {
            if (id == null || !UUID_FORMAT.matcher(id).matches()) {
                throw new IllegalArgumentException("Identifiant utilisateur invalide");
            }
        }
        return utilisateurIds;
    }
}