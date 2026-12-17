
package fr.eseo.sigl.alterneo.apprentis.utilisateur.controller;

import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.CreateUserRequest;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.UserResponse;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.service.KeycloakAdminService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class UtilisateurControllerTest {

    private static final String USER_ID =
            "37ef46fa-2067-4eb8-8360-bbdace529493";

    @Mock
    private KeycloakAdminService keycloakAdminService;

    @InjectMocks
    private UtilisateurController utilisateurController;

    @Test
    void createUser_shouldReturn201_whenUserIsCreated() {

        CreateUserRequest request = new CreateUserRequest(
                "jdupont",
                "jdupont@example.com",
                "Jean",
                "Dupont",
                Set.of("APPRENTI")
        );

        UserResponse userResponse = new UserResponse(
                USER_ID,
                "jdupont",
                "jdupont@example.com",
                "Jean",
                "Dupont",
                Set.of("APPRENTI"),
                true
        );

        when(keycloakAdminService.createUser(request))
                .thenReturn(userResponse);

        ResponseEntity<UserResponse> response =
                utilisateurController.createUser(request);

        assertEquals(
                HttpStatus.CREATED,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                USER_ID,
                response.getBody().id()
        );

        assertEquals(
                "jdupont",
                response.getBody().username()
        );

        verify(keycloakAdminService, times(1))
                .createUser(request);
    }

    @Test
    void disableUser_shouldReturn204_whenAccountIsDisabled() {

        doNothing().when(keycloakAdminService)
                .disableUser(USER_ID);

        ResponseEntity<Void> response =
                utilisateurController.disableUser(USER_ID);

        assertEquals(
                HttpStatus.NO_CONTENT,
                response.getStatusCode()
        );

        assertNull(response.getBody());

        verify(keycloakAdminService, times(1))
                .disableUser(USER_ID);
    }


    @Test
    void resetUserPassword_shouldReturn204_whenRequestIsSuccessful() {

        UUID userId = UUID.fromString(USER_ID);

        doNothing().when(keycloakAdminService)
                .resetUserPassword(userId);

        ResponseEntity<Void> response =
                utilisateurController.resetUserPassword(userId);

        assertEquals(
                HttpStatus.NO_CONTENT,
                response.getStatusCode()
        );

        assertNull(response.getBody());

        verify(keycloakAdminService, times(1))
                .resetUserPassword(userId);
    }

}
