
package fr.eseo.sigl.alterneo.apprentis.utilisateur.service;

import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.CreateUserRequest;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.UserResponse;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.exception.KeycloakException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class KeycloakAdminServiceTest {

    private static final String SERVER_URL = "http://localhost:8180";
    private static final String REALM = "alterneo";

    private static final String TOKEN_URL =
            SERVER_URL + "/realms/" + REALM
                    + "/protocol/openid-connect/token";

    private static final String ADMIN_USERS_URL =
            SERVER_URL + "/admin/realms/" + REALM + "/users";

    private static final String USER_ID = "user-123";

    private static final String USER_URL =
            ADMIN_USERS_URL + "/" + USER_ID;

    private RestClient.Builder restClientBuilder;

    private MockRestServiceServer mockServer;

    private KeycloakAdminService service;

    @BeforeEach
    void setUp() {

        restClientBuilder = RestClient.builder();

        mockServer = MockRestServiceServer
                .bindTo(restClientBuilder)
                .build();

        service = new KeycloakAdminService(restClientBuilder);

        ReflectionTestUtils.setField(
                service, "serverUrl", SERVER_URL
        );

        ReflectionTestUtils.setField(
                service, "realm", REALM
        );

        ReflectionTestUtils.setField(
                service, "clientId", "alterneo-admin"
        );

        ReflectionTestUtils.setField(
                service, "clientSecret", "test-secret"
        );
    }

    private void expectAdminToken() {

        mockServer.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(
                        MediaType.APPLICATION_FORM_URLENCODED
                ))
                .andRespond(withSuccess(
                        """
                        {
                            "access_token": "admin-token"
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));
    }

    private void expectUserCreation() {

        mockServer.expect(requestTo(ADMIN_USERS_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer admin-token"
                ))
                .andRespond(
                        withStatus(HttpStatus.CREATED)
                                .location(URI.create(
                                        ADMIN_USERS_URL + "/user-123"
                                ))
                );
    }

    private void expectRoleRetrieval() {

        mockServer.expect(requestTo(
                        SERVER_URL + "/admin/realms/" + REALM
                                + "/roles/APPRENTI"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer admin-token"
                ))
                .andRespond(withSuccess(
                        """
                        {
                            "id": "role-1",
                            "name": "APPRENTI"
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));
    }

    private CreateUserRequest validRequest() {

        return new CreateUserRequest(
                "jdupont",
                "jdupont@example.com",
                "Jean",
                "Dupont",
                Set.of("APPRENTI")
        );
    }

    @Test
    void createUser_shouldReturnUserResponse_whenCreationIsSuccessful() {

        expectAdminToken();
        expectUserCreation();
        expectRoleRetrieval();

        mockServer.expect(requestTo(
                        ADMIN_USERS_URL + "/user-123/role-mappings/realm"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer admin-token"
                ))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        UserResponse response = service.createUser(validRequest());

        assertNotNull(response);
        assertEquals("user-123", response.id());
        assertEquals("jdupont", response.username());
        assertEquals("jdupont@example.com", response.email());
        assertEquals("Jean", response.firstName());
        assertEquals("Dupont", response.lastName());
        assertEquals(Set.of("APPRENTI"), response.roles());
        assertTrue(response.enabled());

        mockServer.verify();
    }

    @Test
    void createUser_shouldThrowException_whenTokenRequestFails() {

        mockServer.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThrows(
                KeycloakException.class,
                () -> service.createUser(validRequest())
        );

        mockServer.verify();
    }

    @Test
    void createUser_shouldThrowException_whenAccessTokenIsMissing() {

        mockServer.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{}",
                        MediaType.APPLICATION_JSON
                ));

        KeycloakException exception = assertThrows(
                KeycloakException.class,
                () -> service.createUser(validRequest())
        );

        assertTrue(
                exception.getMessage().contains(
                        "Keycloak n'a pas retourné de token"
                )
        );

        mockServer.verify();
    }

    @Test
    void createUser_shouldThrowException_whenLocationIsMissing() {

        expectAdminToken();

        mockServer.expect(requestTo(ADMIN_USERS_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CREATED));

        KeycloakException exception = assertThrows(
                KeycloakException.class,
                () -> service.createUser(validRequest())
        );

        assertTrue(
                exception.getMessage().contains(
                        "identifiant Keycloak introuvable"
                )
        );

        mockServer.verify();
    }

    @Test
    void createUser_shouldThrowException_whenRolesAreEmpty() {

        expectAdminToken();
        expectUserCreation();

        CreateUserRequest request = new CreateUserRequest(
                "jdupont",
                "jdupont@example.com",
                "Jean",
                "Dupont",
                Set.of()
        );

        KeycloakException exception = assertThrows(
                KeycloakException.class,
                () -> service.createUser(request)
        );

        assertTrue(
                exception.getMessage().contains(
                        "Au moins un rôle"
                )
        );

        mockServer.verify();
    }

    @Test
    void createUser_shouldThrowException_whenRoleRetrievalFails() {

        expectAdminToken();
        expectUserCreation();

        mockServer.expect(requestTo(
                        SERVER_URL + "/admin/realms/" + REALM
                                + "/roles/APPRENTI"
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(
                KeycloakException.class,
                () -> service.createUser(validRequest())
        );

        mockServer.verify();
    }

    @Test
    void createUser_shouldThrowException_whenRoleAssignmentFails() {

        expectAdminToken();
        expectUserCreation();
        expectRoleRetrieval();

        mockServer.expect(requestTo(
                        ADMIN_USERS_URL + "/user-123/role-mappings/realm"
                ))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThrows(
                KeycloakException.class,
                () -> service.createUser(validRequest())
        );

        mockServer.verify();
    }


    @Test
    void disableUser_shouldDisableAccount_whenRequestIsSuccessful() {

        expectAdminToken();

        // Récupération de l'utilisateur
        mockServer.expect(requestTo(USER_URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer admin-token"
                ))
                .andRespond(withSuccess(
                        """
                        {
                            "id": "user-123",
                            "username": "jdupont",
                            "enabled": true
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        // Mise à jour de son statut
        mockServer.expect(requestTo(USER_URL))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer admin-token"
                ))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.enabled").value(false))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        assertDoesNotThrow(() -> service.disableUser(USER_ID));

        mockServer.verify();
    }

    @Test
    void disableUser_shouldThrowException_whenTokenRequestFails() {

        mockServer.expect(requestTo(TOKEN_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThrows(
                KeycloakException.class,
                () -> service.disableUser(USER_ID)
        );

        mockServer.verify();
    }

    @Test
    void disableUser_shouldThrowException_whenUserDoesNotExist() {

        expectAdminToken();

        mockServer.expect(requestTo(USER_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(
                KeycloakException.class,
                () -> service.disableUser(USER_ID)
        );

        mockServer.verify();
    }

    @Test
    void disableUser_shouldThrowException_whenKeycloakRefusesUpdate() {

        expectAdminToken();

        mockServer.expect(requestTo(USER_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        {
                            "id": "user-123",
                            "username": "jdupont",
                            "enabled": true
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        mockServer.expect(requestTo(USER_URL))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThrows(
                KeycloakException.class,
                () -> service.disableUser(USER_ID)
        );

        mockServer.verify();
    }

}
