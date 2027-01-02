package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import fr.eseo.sigl.alterneo.projets.equipe.KeycloakAnnuaire;
import fr.eseo.sigl.alterneo.projets.equipe.exception.AnnuaireIndisponibleException;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class KeycloakAnnuaireTest {

    private static final String TOKEN_URL =
            "http://kc/realms/alterneo/protocol/openid-connect/token";
    private static final String ROLES_URL =
            "http://kc/admin/realms/alterneo/users/u1/role-mappings/realm/composite";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final KeycloakAnnuaire annuaire =
            new KeycloakAnnuaire(builder, "http://kc", "alterneo", "client", "secret");

    private void tokenOk() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("{\"access_token\":\"t\"}", MediaType.APPLICATION_JSON));
    }

    private void roles(String json) {
        tokenOk();
        server.expect(requestTo(ROLES_URL))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    @Test
    void estCollaborateur_shouldBeTrue_whenRolePresent() {
        roles("[{\"name\":\"COLLABORATEUR\"}]");

        assertTrue(annuaire.estCollaborateur("u1"));
    }

    @Test
    void estCollaborateur_shouldBeFalse_whenRoleAbsent() {
        roles("[{\"name\":\"APPRENTI\"}]");

        assertFalse(annuaire.estCollaborateur("u1"));
    }

    @Test
    void estCollaborateur_shouldBeFalse_whenUserUnknown() {
        tokenOk();
        server.expect(requestTo(ROLES_URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertFalse(annuaire.estCollaborateur("u1"));
    }

    @Test
    void estCollaborateur_shouldThrow_whenKeycloakFails() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(AnnuaireIndisponibleException.class,
                () -> annuaire.estCollaborateur("u1"));
    }

    @Test
    void estCollaborateur_shouldThrow_whenTokenMissing() {
        server.expect(requestTo(TOKEN_URL))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThrows(AnnuaireIndisponibleException.class,
                () -> annuaire.estCollaborateur("u1"));
    }
}