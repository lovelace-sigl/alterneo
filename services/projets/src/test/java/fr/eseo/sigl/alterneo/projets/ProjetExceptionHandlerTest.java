package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;

class ProjetExceptionHandlerTest {

    private final ProjetExceptionHandler handler = new ProjetExceptionHandler();

    @Test
    void donneesInvalides_shouldReturn400WithExceptionMessage() {
        ProblemDetail probleme =
                handler.donneesInvalides(new IllegalArgumentException("Le champ nom est obligatoire"));

        assertEquals(400, probleme.getStatus());
        assertEquals("Le champ nom est obligatoire", probleme.getDetail());
    }

    @Test
    void jsonIllisible_shouldReturn400WithGenericMessage() {
        ProblemDetail probleme =
                handler.jsonIllisible(mock(HttpMessageNotReadableException.class));

        assertEquals(400, probleme.getStatus());
        assertEquals("Requête illisible : vérifier le JSON et le format des dates (AAAA-MM-JJ)",
                probleme.getDetail());
    }
}