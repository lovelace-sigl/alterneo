package fr.eseo.sigl.alterneo.projets.projet.exception;

import fr.eseo.sigl.alterneo.projets.projet.controller.ProjetController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ProjetController.class)
public class ProjetExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail donneesInvalides(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail jsonIllisible(HttpMessageNotReadableException e) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Requête illisible : vérifier le JSON et le format des dates (AAAA-MM-JJ)"
        );
    }

    @ExceptionHandler(ProjetIntrouvableException.class)
    public ProblemDetail projetIntrouvable(ProjetIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}