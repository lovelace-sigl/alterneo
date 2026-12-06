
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

@ExtendWith(MockitoExtension.class)
class UtilisateurControllerTest {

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
                "user-123",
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
                "user-123",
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

        String userId = "user-123";

        doNothing().when(keycloakAdminService)
                .disableUser(userId);

        ResponseEntity<Void> response =
                utilisateurController.disableUser(userId);

        assertEquals(
                HttpStatus.NO_CONTENT,
                response.getStatusCode()
        );

        assertNull(response.getBody());

        verify(keycloakAdminService, times(1))
                .disableUser(userId);
    }

}
