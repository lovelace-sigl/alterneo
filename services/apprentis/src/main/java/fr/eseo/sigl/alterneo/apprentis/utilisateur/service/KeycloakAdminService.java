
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
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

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
     * Construit une URI vers une ressource du realm Keycloak.
     */
    private URI buildRealmUri(String... pathSegments) {

        return UriComponentsBuilder
                .fromUriString(serverUrl)
                .pathSegment("realms", realm)
                .pathSegment(pathSegments)
                .build()
                .encode()
                .toUri();
    }

    /**
     * Construit une URI vers l'API d'administration Keycloak.
     */
    private URI buildAdminUri(String... pathSegments) {

        return UriComponentsBuilder
                .fromUriString(serverUrl)
                .pathSegment("admin", "realms", realm)
                .pathSegment(pathSegments)
                .build()
                .encode()
                .toUri();
    }

    /**
     * Vérifie le format UUID d'un identifiant utilisateur
     * et retourne sa représentation canonique.
     */
    private String validateUserId(String userId) {

        try {
            UUID parsedId = UUID.fromString(userId);

            if (!parsedId.toString().equalsIgnoreCase(userId)) {
                throw new IllegalArgumentException();
            }

            return parsedId.toString();

        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est invalide.",
                    e
            );
        }
    }

    /**
     * Récupère et valide l'identifiant utilisateur
     * retourné par Keycloak dans l'en-tête Location.
     */
    private String extractUserIdFromLocation(String location) {

        if (location == null || location.isBlank()) {
            throw new KeycloakException(
                    "Utilisateur créé, mais identifiant Keycloak introuvable."
            );
        }

        try {
            URI locationUri = URI.create(location);
            String path = locationUri.getPath();

            if (path == null || path.isBlank()) {
                throw new IllegalArgumentException();
            }

            String userId = path.substring(path.lastIndexOf('/') + 1);

            return validateUserId(userId);

        } catch (IllegalArgumentException e) {
            throw new KeycloakException(
                    "L'identifiant retourné par Keycloak est invalide.",
                    e
            );
        }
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
                    .uri(buildRealmUri(
                            "protocol",
                            "openid-connect",
                            "token"
                    ))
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
                    "Impossible d'obtenir le token administrateur Keycloak. "
                            + "Code HTTP : " + e.getStatusCode(),
                    e
            );
        }
    }

    /**
     * Crée un utilisateur dans le realm et lui attribue ses rôles.
     */

    public UserResponse createUser(CreateUserRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "La demande de création est obligatoire."
            );
        }

        Set<String> roles = request.roles();

        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException(
                    "Au moins un rôle doit être attribué à l'utilisateur."
            );
        }

        String token = getAdminAccessToken();

        Map<String, Object> userRepresentation = Map.of(
                "username", request.username(),
                "email", request.email(),
                "firstName", request.firstName(),
                "lastName", request.lastName(),
                "enabled", true,
                "emailVerified", false
        );

        try {
            var response = restClient.post()
                    .uri(buildAdminUri("users"))
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + token
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(userRepresentation)
                    .retrieve()
                    .toBodilessEntity();

            String location = response.getHeaders()
                    .getFirst(HttpHeaders.LOCATION);

            String userId = extractUserIdFromLocation(location);

            assignRealmRoles(userId, roles, token);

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
                    "Erreur lors de la création de l'utilisateur dans Keycloak. "
                            + "Code HTTP : " + e.getStatusCode(),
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

        String safeUserId = validateUserId(userId);

        List<Map<String, Object>> rolesToAssign = roleNames.stream()
                .map(roleName -> getRealmRole(roleName, token))
                .toList();

        try {
            restClient.post()
                    .uri(buildAdminUri(
                            "users",
                            safeUserId,
                            "role-mappings",
                            "realm"
                    ))
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + token
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(rolesToAssign)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Impossible d'attribuer les rôles à l'utilisateur. "
                            + "Code HTTP : " + e.getStatusCode(),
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
                    .uri(buildAdminUri("roles", roleName))
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + token
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Échec de récupération du rôle dans Keycloak. "
                            + "Code HTTP : " + e.getStatusCode(),
                    e
            );
        }
    }

    /**
     * Désactive un compte utilisateur sans le supprimer.
     */
    public void disableUser(String userId) {

        String safeUserId = validateUserId(userId);

        URI userUri = buildAdminUri("users", safeUserId);

        String token = getAdminAccessToken();

        try {
            Map<String, Object> userRepresentation = restClient.get()
                    .uri(userUri)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + token
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (userRepresentation == null) {
                throw new KeycloakException(
                        "Utilisateur introuvable dans Keycloak."
                );
            }

            userRepresentation.put("enabled", false);

            restClient.put()
                    .uri(userUri)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + token
                    )
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(userRepresentation)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Impossible de désactiver l'utilisateur. "
                            + "Code HTTP : " + e.getStatusCode(),
                    e
            );
        }
    }


    /**
     * Déclenche l'envoi d'un courriel permettant à un utilisateur
     * de réinitialiser son mot de passe via Keycloak.
     *
     * L'utilisateur définit lui-même son nouveau mot de passe.
     */

    public void resetUserPassword(UUID userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est obligatoire."
            );
        }

        // L'UUID typé garantit un identifiant valide pour le chemin de l'URI.
        String token = getAdminAccessToken();

        // Réutilisation de la méthode commune d'envoi du courriel.
        sendPasswordUpdateEmail(userId, token);
    }



    public void requestPasswordReset(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "L'adresse e-mail est obligatoire."
            );
        }

        String token = getAdminAccessToken();

        URI searchUri = UriComponentsBuilder
                .fromUri(buildAdminUri("users"))
                .queryParam("email", email.trim())
                .queryParam("exact", true)
                .queryParam("max", 2)
                .build()
                .encode()
                .toUri();

        try {
            List<Map<String, Object>> users = restClient.get()
                    .uri(searchUri)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            // Aucun compte ou plusieurs comptes : aucune action.
            if (users == null || users.size() != 1) {
                return;
            }

            Map<String, Object> user = users.get(0);

            // Ne pas envoyer de lien à un compte désactivé.
            if (!Boolean.TRUE.equals(user.get("enabled"))) {
                return;
            }

            Object userId = user.get("id");

            if (!(userId instanceof String id)) {
                return;
            }

            sendPasswordUpdateEmail(UUID.fromString(id), token);

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Erreur lors de la demande de réinitialisation du mot de passe : "
                            + e.getStatusCode(),
                    e
            );
        }
    }

    private void sendPasswordUpdateEmail(UUID userId, String token) {
        URI resetPasswordUri = buildAdminUri(
                "users",
                userId.toString(),
                "execute-actions-email"
        );

        try {
            restClient.put()
                    .uri(resetPasswordUri)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of("UPDATE_PASSWORD"))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {
            throw new KeycloakException(
                    "Erreur lors de l'envoi du courriel de réinitialisation : "
                            + e.getStatusCode(),
                    e
            );
        }
    }



}
