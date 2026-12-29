package fr.eseo.sigl.alterneo.apprentis.contact;

public record ContactRequest(
        String nom, String prenom, String email, String telephone, TypeContact type) { }