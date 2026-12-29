package fr.eseo.sigl.alterneo.apprentis.profil;

import java.util.List;

public record ProfilRequest(List<String> competences, List<String> technologies) { }