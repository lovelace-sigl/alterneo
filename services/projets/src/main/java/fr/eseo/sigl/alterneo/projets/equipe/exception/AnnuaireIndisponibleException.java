package fr.eseo.sigl.alterneo.projets.equipe.exception;

public class AnnuaireIndisponibleException extends RuntimeException {

    public AnnuaireIndisponibleException(Throwable cause) {
        super("Impossible de vérifier l'utilisateur auprès de Keycloak", cause);
    }
}