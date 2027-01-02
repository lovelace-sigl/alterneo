package fr.eseo.sigl.alterneo.projets.equipe.exception;

import fr.eseo.sigl.alterneo.projets.equipe.controller.EquipeController;
import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetIntrouvableException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = EquipeController.class)
public class EquipeExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ProblemDetail requeteInvalide(Exception e) {
        String detail = e instanceof IllegalArgumentException ? e.getMessage() : "Requête illisible";
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler({ProjetIntrouvableException.class, EquipeIntrouvableException.class})
    public ProblemDetail introuvable(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    public ProblemDetail conflit(ConflitException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(AnnuaireIndisponibleException.class)
    public ProblemDetail annuaireIndisponible(AnnuaireIndisponibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, e.getMessage());
    }
}