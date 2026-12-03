
package fr.eseo.sigl.alterneo.apprentis.utilisateur.dto;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UtilisateurDtoTest {

    @Test
    void createUserRequest_shouldStoreAllFields() {

        CreateUserRequest request = new CreateUserRequest(
                "jdupont",
                "jdupont@example.com",
                "Jean",
                "Dupont",
                Set.of("ADMIN", "APPRENTI")
        );

        assertEquals("jdupont", request.username());
        assertEquals("jdupont@example.com", request.email());
        assertEquals("Jean", request.firstName());
        assertEquals("Dupont", request.lastName());
        assertEquals(
                Set.of("ADMIN", "APPRENTI"),
                request.roles()
        );
    }

    @Test
    void userResponse_shouldStoreAllFields() {

        UserResponse response = new UserResponse(
                "user-123",
                "jdupont",
                "jdupont@example.com",
                "Jean",
                "Dupont",
                Set.of("APPRENTI"),
                true
        );

        assertEquals("user-123", response.id());
        assertEquals("jdupont", response.username());
        assertEquals("jdupont@example.com", response.email());
        assertEquals("Jean", response.firstName());
        assertEquals("Dupont", response.lastName());
        assertEquals(Set.of("APPRENTI"), response.roles());
        assertTrue(response.enabled());
    }
}
