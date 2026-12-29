package fr.eseo.sigl.alterneo.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de la passerelle.
 *
 * <p>Ils tournent <strong>hors ligne</strong> : ni Keycloak ni les
 * microservices ne sont démarrés. C'est possible parce que la configuration
 * renseigne {@code jwk-set-uri} plutôt que de laisser Spring découvrir
 * l'émetteur au démarrage — la découverte aurait exigé un appel réseau à la
 * création du contexte, et la chaîne d'intégration serait rouge dans le
 * runner GitHub.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.cloud.gateway.routes[0].id=apprentis",
        "spring.cloud.gateway.routes[0].uri=http://localhost:9",
        "spring.cloud.gateway.routes[0].predicates[0]=Path=/api/apprentis/**",
        "spring.cloud.gateway.routes[1].id=projets",
        "spring.cloud.gateway.routes[1].uri=http://localhost:9",
        "spring.cloud.gateway.routes[1].predicates[0]=Path=/api/projets/**"
})
class GatewayApplicationTests {

    @Autowired
    private WebTestClient client;

    @Test
    @DisplayName("Le contexte Spring se charge sans Keycloak ni microservice")
    void leContexteSeCharge() {
        assertThat(client).isNotNull();
    }

    @Test
    @DisplayName("Sans jeton, une route protégée répond 401 et non 404 ou 500")
    void sansJetonCestUn401() {
        client.get().uri("/api/apprentis/ping")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    @DisplayName("Sans jeton, la route du service Projets répond 401 elle aussi")
    void projetsExigeUnJeton() {
        client.get().uri("/api/projets")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    @DisplayName("Sans jeton, /api/moi répond 401")
    void moiExigeUnJeton() {
        client.get().uri("/api/moi")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    @DisplayName("La sonde de santé répond sans jeton — Docker et Azure l'interrogent")
    void laSondeDeSanteEstOuverte() {
        client.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("Une requête préalable CORS passe sans jeton")
    void laRequetePrealableCorsPasse() {
        client.options().uri("/api/apprentis/ping")
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "GET")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:5173");
    }
}
