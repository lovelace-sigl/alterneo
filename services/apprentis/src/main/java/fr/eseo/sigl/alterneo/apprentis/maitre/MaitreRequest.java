package fr.eseo.sigl.alterneo.apprentis.maitre;

public record MaitreRequest(
        String nom, String prenom, String email, String telephone, String fonction) { }