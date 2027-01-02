package fr.eseo.sigl.alterneo.projets.equipe;

import java.util.List;
import java.util.Map;

import fr.eseo.sigl.alterneo.projets.equipe.exception.AnnuaireIndisponibleException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class KeycloakAnnuaire implements AnnuaireUtilisateurs {

    private final RestClient restClient;
    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeycloakAnnuaire(RestClient.Builder builder,
                            @Value("${keycloak.server-url}") String serverUrl,
                            @Value("${keycloak.realm}") String realm,
                            @Value("${keycloak.admin.client-id}") String clientId,
                            @Value("${keycloak.admin.client-secret}") String clientSecret) {
        this.restClient = builder.build();
        this.serverUrl = serverUrl;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Override
    public boolean estCollaborateur(String utilisateurId) {
        try {
            List<Map<String, Object>> roles = restClient.get()
                    .uri(serverUrl + "/admin/realms/{realm}/users/{id}/role-mappings/realm/composite",
                            realm, utilisateurId)
                    .headers(headers -> headers.setBearerAuth(token()))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            return roles != null && roles.stream()
                    .anyMatch(role -> "COLLABORATEUR".equals(role.get("name")));
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (RestClientException e) {
            throw new AnnuaireIndisponibleException(e);
        }
    }

    private String token() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        Map<String, Object> response = restClient.post()
                .uri(serverUrl + "/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (response == null || response.get("access_token") == null) {
            throw new AnnuaireIndisponibleException(null);
        }
        return response.get("access_token").toString();
    }
}