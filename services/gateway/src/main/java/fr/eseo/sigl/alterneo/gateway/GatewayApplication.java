package fr.eseo.sigl.alterneo.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Passerelle d'API de la plate-forme Alterneo.
 *
 * <p>Seul composant exposé à l'extérieur. Elle remplit trois rôles :
 * router les requêtes vers le bon microservice, vérifier le jeton JWT, et
 * porter la configuration CORS du client React.
 *
 * <p>Elle ne contient aucune règle métier. Elle sait <em>qui</em> appelle ;
 * savoir ce que l'appelant a le droit de voir revient aux services, qui
 * seuls détiennent la donnée nécessaire à cette décision.
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
