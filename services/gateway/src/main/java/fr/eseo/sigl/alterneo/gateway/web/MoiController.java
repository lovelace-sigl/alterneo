package fr.eseo.sigl.alterneo.gateway.web;

import java.time.Instant;
import java.util.LinkedHashMap;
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

    /** Valeur renvoyée pour « expire dans » quand le jeton ne porte pas d'expiration. */
    static final long SANS_EXPIRATION = -1L;

    @GetMapping(value = "/api/moi", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> moi(@AuthenticationPrincipal Jwt jwt) {

        Instant expiration = jwt.getExpiresAt();

        // LinkedHashMap et non Map.of : l'ordre des clés reste lisible, et
        // surtout Map.of refuse les valeurs nulles — un jeton sans sujet ou
        // sans émetteur ferait alors échouer l'appel par une exception plutôt
        // que par une réponse exploitable.
        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("sujet", texte(jwt.getSubject()));
        reponse.put("utilisateur", texte(jwt.getClaims().get("preferred_username")));
        reponse.put("courriel", texte(jwt.getClaims().get("email")));
        reponse.put("emetteur", texte(jwt.getIssuer()));
        reponse.put("roles", rolesDuRealm(jwt));
        reponse.put("expireLe", expiration == null ? "" : expiration.toString());
        reponse.put("expireDansSecondes", secondesRestantes(expiration));
        return reponse;
    }

    /**
     * Extrait les rôles que Keycloak range dans {@code realm_access.roles}.
     * Renvoie une liste vide, jamais {@code null}, si la structure attendue
     * est absente — ce qui arrive avec un jeton émis par un autre fournisseur,
     * ou par un client à qui le mapper de rôles n'a pas été attribué.
     */
    private static List<String> rolesDuRealm(Jwt jwt) {
        Object realmAccess = jwt.getClaim("realm_access");
        if (realmAccess instanceof Map<?, ?> acces
                && acces.get("roles") instanceof List<?> liste) {
            return liste.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

    /** Secondes restantes avant expiration, jamais négatif. */
    private static long secondesRestantes(Instant expiration) {
        if (expiration == null) {
            return SANS_EXPIRATION;
        }
        return Math.max(0L, expiration.getEpochSecond() - Instant.now().getEpochSecond());
    }

    private static String texte(Object valeur) {
        return valeur == null ? "" : String.valueOf(valeur);
    }
}
