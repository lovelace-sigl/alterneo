package fr.eseo.sigl.alterneo.apprentis.profil;

import java.util.Set;

public record ProfilResponse(Set<String> competences, Set<String> technologies) { }