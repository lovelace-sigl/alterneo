package fr.eseo.sigl.alterneo.projets.equipe;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public record EquipeResponse(UUID id, String nom, String cpId, Set<String> membres) {

    /** Le chef de projet fait partie d'office des membres. */
    public static EquipeResponse from(Equipe equipe) {
        Set<String> membres = new HashSet<>(equipe.getMembres());
        membres.add(equipe.getCpId());
        return new EquipeResponse(equipe.getId(), equipe.getNom(), equipe.getCpId(), membres);
    }
}