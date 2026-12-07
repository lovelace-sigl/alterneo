package fr.eseo.sigl.alterneo.apprentis.utilisateur.service;

import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.CreateUserRequest;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.UserResponse;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.exception.KeycloakException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.net.URI;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class KeycloakAdminService {

    private final RestClient restClient;

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Value("${keycloak.admin.client-secret}")
    private String clientSecret;

    public KeycloakAdminService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /**
     * Obtient un token technique auprès de Keycloak.
     */
    private String getAdminAccessToken() {

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        try {
            Map<String, Object> response = restClient.post()
                    .uri(serverUrl + "/realms/" + realm
                            + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null || response.get("access_token") == null) {
                throw new KeycloakException(
                        "Keycloak n'a pas retourné de token d'accès."
                );
            }

            return response.get("access_token").toString();

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Impossible d'obtenir le token administrateur Keycloak : "
                            + e.getStatusCode(),
                    e
            );
        }
    }

    /**
     * Crée un utilisateur dans le realm et lui attribue ses rôles.
     */
    public UserResponse createUser(CreateUserRequest request) {

        String token = getAdminAccessToken();

        // 1. Préparer les informations de l'utilisateur
        Map<String, Object> userRepresentation = Map.of(
                "username", request.username(),
                "email", request.email(),
                "firstName", request.firstName(),
                "lastName", request.lastName(),
                "enabled", true,
                "emailVerified", false
        );

        try {
            // 2. Créer l'utilisateur dans Keycloak
            var response = restClient.post()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(userRepresentation)
                    .retrieve()
                    .toBodilessEntity();

            // Keycloak retourne normalement l'ID dans l'en-tête Location
            String location = response.getHeaders()
                    .getFirst(HttpHeaders.LOCATION);

            if (location == null || location.isBlank()) {
                throw new KeycloakException(
                        "Utilisateur créé, mais identifiant Keycloak introuvable."
                );
            }

            String userId = location.substring(location.lastIndexOf('/') + 1);

            // 3. Attribuer les rôles demandés
            Set<String> roles = request.roles();

            if (roles == null || roles.isEmpty()) {
                throw new KeycloakException(
                        "Au moins un rôle doit être attribué à l'utilisateur."
                );
            }

            assignRealmRoles(userId, roles, token);

            // 4. Retourner les informations du compte créé
            return new UserResponse(
                    userId,
                    request.username(),
                    request.email(),
                    request.firstName(),
                    request.lastName(),
                    roles,
                    true
            );

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Erreur lors de la création de l'utilisateur dans Keycloak : "
                            + e.getStatusCode(),
                    e
            );
        }
    }

    /**
     * Récupère les rôles du realm et les associe à l'utilisateur.
     */
    private void assignRealmRoles(
            String userId,
            Set<String> roleNames,
            String token
    ) {

        List<Map<String, Object>> rolesToAssign = roleNames.stream()
                .map(roleName -> getRealmRole(roleName, token))
                .toList();

        try {
            restClient.post()
                    .uri(serverUrl + "/admin/realms/" + realm
                            + "/users/" + userId + "/role-mappings/realm")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(rolesToAssign)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Impossible d'attribuer les rôles à l'utilisateur : "
                            + e.getStatusCode(),
                    e
            );
        }
    }

    /**
     * Recherche un rôle existant dans le realm.
     */
    private Map<String, Object> getRealmRole(
            String roleName,
            String token
    ) {
        try {
            return restClient.get()
                    .uri(serverUrl + "/admin/realms/" + realm
                            + "/roles/" + roleName)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Échec de récupération du rôle '" + roleName
                            + "' dans le realm '" + realm
                            + "'. Code HTTP : " + e.getStatusCode()
                            + ". Réponse Keycloak : "
                            + e.getResponseBodyAsString(),
                    e
            );
        }

    }



    public void disableUser(String userId) {

        // 1. Vérifier le format de l'identifiant Keycloak
        try {
            UUID parsedId = UUID.fromString(userId);

            if (!parsedId.toString().equalsIgnoreCase(userId)) {
                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est invalide."
            );
        }

        // 2. Construire une URI en encodant chaque segment
        URI userUri = UriComponentsBuilder
                .fromUriString(serverUrl)
                .pathSegment("admin", "realms", realm, "users", userId)
                .build()
                .encode()
                .toUri();

        // 3. Récupérer le token administrateur
        String token = getAdminAccessToken();

        try {
            // 4. Récupérer les informations de l'utilisateur
            Map<String, Object> userRepresentation = restClient.get()
                    .uri(userUri)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (userRepresentation == null) {
                throw new KeycloakException(
                        "Utilisateur introuvable dans Keycloak."
                );
            }

            // 5. Désactiver le compte
            userRepresentation.put("enabled", false);

            restClient.put()
                    .uri(userUri)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(userRepresentation)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Impossible de désactiver l'utilisateur. Code HTTP : "
                            + e.getStatusCode()
                            + ". Réponse Keycloak : "
                            + e.getResponseBodyAsString(),
                    e
            );
        }
    }

}

