package fr.eseo.sigl.alterneo.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Vérifie que la passerelle déclare bien une route pour chaque microservice
 * livré.
 *
 * <p>Pourquoi une classe à part : {@link GatewayApplicationTests} remplace la
 * liste des routes par une route factice pointant sur un port mort, afin de
 * tester la sécurité sans démarrer de service. Or Spring Boot ne fusionne pas
 * les listes entre sources de propriétés — la source la plus prioritaire
 * remplace la liste entière. Les tests de cette classe-là ne voient donc
 * jamais la configuration réelle.
 *
 * <p>Ici, aucune surcharge : c'est bien le contenu d'{@code application.yml}
 * qui est examiné. Déclarer une route ne provoque aucune connexion, seule une
 * requête réellement transmise le ferait ; ces tests restent donc hors ligne.
 *
 * <p>Ce qu'ils attrapent : un microservice livré sans route, c'est-à-dire un
 * service injoignable depuis le client React, puisque la passerelle est le
 * seul point exposé. C'est arrivé au service Projets, resté invisible après
 * sa fusion sur main.
 */
@SpringBootTest
class RoutesDeclareesTest {

    @Autowired
    private RouteLocator routeLocator;

    private List<String> identifiantsDesRoutes() {
        return routeLocator.getRoutes().map(Route::getId).collectList().block();
    }

    @Test
    @DisplayName("Chaque microservice livré a sa route dans la passerelle")
    void chaqueServiceALaSienne() {
        assertThat(identifiantsDesRoutes())
                .as("ajoute la route du service dans application.yml, "
                        + "sinon le client React ne peut pas l'atteindre")
                .contains("apprentis", "projets");
    }

    @Test
    @DisplayName("Les routes visent des adresses paramétrables, jamais codées en dur")
    void lesAdressesSontParametrables() {
        List<String> cibles = routeLocator.getRoutes()
                .map(route -> route.getUri().toString())
                .collectList()
                .block();

        // En test, aucune variable d'environnement n'est posée : les valeurs
        // par défaut d'application.yml s'appliquent, et elles visent
        // localhost. Une adresse en nom d'hôte Docker ici signifierait que le
        // défaut sert l'orchestrateur plutôt que le poste de développement,
        // ce que la configuration s'interdit depuis la PR #147.
        assertThat(cibles).allSatisfy(cible ->
                assertThat(cible).contains("localhost"));
    }
}
