package fr.eseo.sigl.alterneo.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Configuration de sécurité de la passerelle.
 *
 * <p><strong>Attention :</strong> Spring Cloud Gateway est réactif, bâti sur
 * WebFlux. La configuration passe donc par {@link SecurityWebFilterChain} et
 * {@code @EnableWebFluxSecurity}, et non par le modèle servlet que montrent la
 * plupart des exemples. Du code recopié d'un exemple servlet ne compilera pas
 * — ou, plus dangereux, compilera sans rien filtrer.
 */
@Configuration
@EnableWebFluxSecurity
public class SecuriteConfig {

    @Bean
    public SecurityWebFilterChain chaineDeFiltres(ServerHttpSecurity http) {
        return http
                // Pas de protection CSRF : la passerelle est une API sans
                // état, authentifiée par un jeton porté dans un en-tête et
                // non par un cookie. Le vecteur que le CSRF protège n'existe
                // donc pas ici. Ce choix serait faux pour une application à
                // session et cookie.
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // Pas de session : chaque requête porte son jeton.
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)

                .authorizeExchange(echanges -> echanges
                        // Les sondes de santé doivent répondre sans jeton :
                        // Docker Compose et Azure Container Apps les
                        // interrogent, et ils n'en ont pas.
                        .pathMatchers("/actuator/health/**", "/actuator/info").permitAll()

                        // Les requêtes préalables CORS partent sans en-tête
                        // d'autorisation : les refuser casserait tous les
                        // appels du navigateur.
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Tout le reste exige un jeton valide.
                        .anyExchange().authenticated())

                // Validation locale du jeton, à partir des clés publiques de
                // Keycloak récupérées une fois et mises en cache. Keycloak
                // n'est donc PAS appelé à chaque requête : la plate-forme
                // continue de répondre s'il est momentanément indisponible.
                //
                // Le jeton reçu est transmis tel quel aux microservices :
                // Spring Cloud Gateway ne retire pas l'en-tête Authorization.
                // C'est volontaire (décision d'architecture) — chaque service
                // le valide à son tour, plutôt que de faire confiance à des
                // en-têtes que la passerelle aurait injectés.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))

                .build();
    }
}
