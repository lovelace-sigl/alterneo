package fr.eseo.sigl.alterneo.gateway.web;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de l'appel de diagnostic {@code /api/moi}.
 *
 * <p>Volontairement sans contexte Spring : le contrôleur est une classe
 * ordinaire qui transforme un {@link Jwt} en réponse. L'instancier
 * directement rend ces tests immédiats et déterministes, et couvre les cas
 * de jeton incomplet qu'un test passant par le réseau n'atteindrait pas.
 */
class MoiControllerTest {

    private final MoiController controleur = new MoiController();

    private static Jwt.Builder jetonDeBase() {
        return Jwt.withTokenValue("jeton-de-test")
                .header("alg", "RS256")
                .subject("3f1c8a90-0b2e-4d7a-9c11-6b5d2e8f4a37")
                .issuer("http://localhost:8180/realms/alterneo")
                .claim("preferred_username", "ytest")
                .claim("email", "ytest@eseo.fr");
    }

    @Test
    @DisplayName("Un jeton complet est restitué champ par champ")
    void jetonComplet() {
        Instant expiration = Instant.now().plus(15, ChronoUnit.MINUTES);
        Jwt jeton = jetonDeBase()
                .claim("realm_access", Map.of("roles", List.of("RH", "APPRENTI")))
                .issuedAt(Instant.now())
                .expiresAt(expiration)
                .build();

        Map<String, Object> reponse = controleur.moi(jeton);

        assertThat(reponse.get("sujet")).isEqualTo("3f1c8a90-0b2e-4d7a-9c11-6b5d2e8f4a37");
        assertThat(reponse.get("utilisateur")).isEqualTo("ytest");
        assertThat(reponse.get("courriel")).isEqualTo("ytest@eseo.fr");
        assertThat(reponse.get("emetteur")).isEqualTo("http://localhost:8180/realms/alterneo");
        assertThat(reponse.get("expireLe")).isEqualTo(expiration.toString());
    }

    @Test
    @DisplayName("Les rôles du realm Keycloak sont extraits de realm_access.roles")
    void rolesExtraits() {
        Jwt jeton = jetonDeBase()
                .claim("realm_access", Map.of("roles", List.of("CHEF_PROJET", "COLLABORATEUR")))
                .build();

        // L'ordre de realm_access.roles est conservé par l'extraction.
        assertThat(controleur.moi(jeton).get("roles"))
                .isEqualTo(List.of("CHEF_PROJET", "COLLABORATEUR"));
    }

    @Test
    @DisplayName("Sans realm_access, la liste des rôles est vide et non nulle")
    void sansRealmAccess() {
        assertThat(controleur.moi(jetonDeBase().build()).get("roles"))
                .isEqualTo(List.of());
    }

    @Test
    @DisplayName("realm_access présent mais sans clé roles : liste vide")
    void realmAccessSansRoles() {
        Jwt jeton = jetonDeBase()
                .claim("realm_access", Map.of("autre", "valeur"))
                .build();

        assertThat(controleur.moi(jeton).get("roles")).isEqualTo(List.of());
    }

    @Test
    @DisplayName("realm_access d'un type inattendu ne fait pas échouer l'appel")
    void realmAccessDeTypeInattendu() {
        Jwt jeton = jetonDeBase().claim("realm_access", "pas-une-structure").build();

        assertThat(controleur.moi(jeton).get("roles")).isEqualTo(List.of());
    }

    @Test
    @DisplayName("Un jeton sans expiration renvoie -1 plutôt qu'une erreur")
    void sansExpiration() {
        Map<String, Object> reponse = controleur.moi(jetonDeBase().build());

        assertThat(reponse.get("expireLe")).isEqualTo("");
        assertThat(reponse.get("expireDansSecondes")).isEqualTo(MoiController.SANS_EXPIRATION);
    }

    @Test
    @DisplayName("Un jeton déjà expiré renvoie 0, jamais une valeur négative")
    void jetonExpire() {
        Jwt jeton = jetonDeBase()
                .issuedAt(Instant.now().minus(2, ChronoUnit.HOURS))
                .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .build();

        assertThat(controleur.moi(jeton).get("expireDansSecondes")).isEqualTo(0L);
    }

    @Test
    @DisplayName("Un jeton valide renvoie un délai d'expiration strictement positif")
    void delaiPositif() {
        Jwt jeton = jetonDeBase()
                .expiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .build();

        assertThat((Long) controleur.moi(jeton).get("expireDansSecondes")).isPositive();
    }

    @Test
    @DisplayName("Un jeton sans sujet ni émetteur renvoie des chaînes vides, sans exception")
    void jetonMinimal() {
        Jwt jeton = Jwt.withTokenValue("minimal")
                .header("alg", "RS256")
                .claim("quelconque", "valeur")
                .build();

        Map<String, Object> reponse = controleur.moi(jeton);

        assertThat(reponse.get("sujet")).isEqualTo("");
        assertThat(reponse.get("emetteur")).isEqualTo("");
        assertThat(reponse.get("utilisateur")).isEqualTo("");
        assertThat(reponse.get("courriel")).isEqualTo("");
    }
}
