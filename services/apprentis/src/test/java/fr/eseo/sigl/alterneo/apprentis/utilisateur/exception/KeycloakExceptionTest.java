
package fr.eseo.sigl.alterneo.apprentis.utilisateur.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KeycloakExceptionTest {

    @Test
    void constructor_shouldStoreMessage() {

        KeycloakException exception =
                new KeycloakException("Erreur Keycloak");

        assertEquals(
                "Erreur Keycloak",
                exception.getMessage()
        );

        assertNull(exception.getCause());
    }

    @Test
    void constructor_shouldStoreMessageAndCause() {

        RuntimeException cause =
                new RuntimeException("Erreur technique");

        KeycloakException exception =
                new KeycloakException("Erreur Keycloak", cause);

        assertEquals(
                "Erreur Keycloak",
                exception.getMessage()
        );

        assertSame(cause, exception.getCause());
    }
}
