package fr.eseo.sigl.alterneo.gateway.web;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Point d'appui pour le développement et le diagnostic : renvoie ce que la
 * passerelle a compris du jeton présenté.
 *
 * <p>Il ne s'agit pas d'une user story mais d'un outil d'équipe. Quand un
 * appel est refusé en 401 ou 403, la première question est toujours la
 * même : « qu'y a-t-il réellement dans mon jeton ? ». Sans cet appel,
 * chacun décode le sien à la main sur un site tiers — ce qu'il ne faut
 * surtout pas faire avec un jeton valide.
 *
 * <p>Cet appel exige un jeton valide : il ne divulgue donc rien que
 * l'appelant ne possède déjà.
 */
@RestController
public class MoiController {

    @GetMapping(value = "/api/moi", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> moi(@AuthenticationPrincipal Jwt jwt) {

        // Keycloak range les rôles du realm dans realm_access.roles.
        Object realmAccess = jwt.getClaim("realm_access");
        List<String> roles = List.of();
        if (realmAccess instanceof Map<?, ?> acces
                && acces.get("roles") instanceof List<?> liste) {
            roles = liste.stream().map(String::valueOf).toList();
        }

        Instant expiration = jwt.getExpiresAt();

        return Map.of(
                "sujet", jwt.getSubject(),
                "utilisateur", String.valueOf(jwt.getClaims().getOrDefault("preferred_username", "")),
                "courriel", String.valueOf(jwt.getClaims().getOrDefault("email", "")),
                "emetteur", String.valueOf(jwt.getIssuer()),
                "roles", roles,
                "expireLe", expiration == null ? "" : expiration.toString(),
                "expireDansSecondes",
                        expiration == null ? -1 : Math.max(0, expiration.getEpochSecond() - Instant.now().getEpochSecond()));
    }
}
