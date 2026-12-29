
package fr.eseo.sigl.alterneo.apprentis.utilisateur.controller;

import fr.eseo.sigl.alterneo.apprentis.config.SecurityConfig;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.service.KeycloakAdminService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UtilisateurController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "keycloak.jwk-set-uri=http://localhost:8180/realms/alterneo/protocol/openid-connect/certs",
        "keycloak.issuer-uri=http://localhost:8180/realms/alterneo"
})
class UtilisateurControllerSecurityTest {

    private static final UUID USER_ID =
            UUID.fromString("37ef46fa-2067-4eb8-8360-bbdace529493");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KeycloakAdminService keycloakAdminService;

    @Test
    void resetUserPassword_shouldReturn204_whenUserIsAdmin() throws Exception {

        mockMvc.perform(post("/api/apprentis/admin/users/{userId}/reset-password", USER_ID)
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )))
                .andExpect(status().isNoContent());

        verify(keycloakAdminService).resetUserPassword(USER_ID);
    }

    @Test
    void resetUserPassword_shouldReturn403_whenUserIsNotAdmin() throws Exception {

        mockMvc.perform(post("/api/apprentis/admin/users/{userId}/reset-password", USER_ID)
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_APPRENTI")
                        )))
                .andExpect(status().isForbidden());

        verifyNoInteractions(keycloakAdminService);
    }

    @Test
    void resetUserPassword_shouldReturn401_whenUserIsNotAuthenticated() throws Exception {

        mockMvc.perform(post("/api/apprentis/admin/users/{userId}/reset-password", USER_ID))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(keycloakAdminService);
    }

    @Test
    void resetUserPassword_shouldReturn400_whenUserIdIsInvalid() throws Exception {

        mockMvc.perform(post("/api/apprentis/admin/users/{userId}/reset-password", "invalid-uuid")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_ADMIN")
                        )))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(keycloakAdminService);
    }
}
