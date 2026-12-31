package fr.eseo.sigl.alterneo.projets.projet.exception;

public class ProjetIntrouvableException extends RuntimeException {

    public ProjetIntrouvableException() {
        super("Projet introuvable");
    }
}