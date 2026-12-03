
package fr.eseo.sigl.alterneo.apprentis.utilisateur.exception;

import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UtilisateurExceptionHandlerTest {

    private final UtilisateurExceptionHandler handler =
            new UtilisateurExceptionHandler();

    @Test
    void handleBadRequest_shouldReturn400() {

        IllegalArgumentException exception =
                new IllegalArgumentException("Données invalides");

        ResponseEntity<Map<String, String>> response =
                handler.handleBadRequest(exception);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "Données invalides",
                response.getBody().get("message")
        );
    }

    @Test
    void handleKeycloakException_shouldReturn502() {

        KeycloakException exception =
                new KeycloakException("Erreur Keycloak");

        ResponseEntity<Map<String, String>> response =
                handler.handleKeycloakException(exception);

        assertEquals(
                HttpStatus.BAD_GATEWAY,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "Erreur Keycloak",
                response.getBody().get("message")
        );
    }
}
