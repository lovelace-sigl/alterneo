package fr.eseo.sigl.alterneo.apprentis.contact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.jwt.Jwt;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;

@DataJpaTest
class MonEcoleControllerTest {

    @Autowired private ContactRepository contacts;
    @Autowired private EcoleRepository ecoles;

    private MonEcoleController controller;
    private Long idPaul;
    private Long idAutreEcole;

    @BeforeEach
    void preparer() {
        Ecole eseo = ecoles.save(new Ecole("ESEO", "Angers"));
        Ecole autre = ecoles.save(new Ecole("Autre école", "Nantes"));

        contacts.save(new ContactEcole(new ContactRequest("Leroy", "Anne", "anne@eseo.fr",
                null, TypeContact.RESPONSABLE_ALTERNANCE), eseo));
        idPaul = contacts.save(new ContactEcole(new ContactRequest("Durand", "Paul",
                "paul@eseo.fr", null, TypeContact.TUTEUR_PEDAGOGIQUE), eseo)).getId();
        idAutreEcole = contacts.save(new ContactEcole(new ContactRequest("Zed", "Zoe",
                "zoe@autre.fr", null, TypeContact.SCOLARITE), autre)).getId();

        controller = new MonEcoleController(contacts);
    }

    private Jwt jeton(String email) {
        return Jwt.withTokenValue("jeton").header("alg", "none")
                .claim("email", email).build();
    }

    @Test
    void listeSeulementLesContactsDeMonEcole() {
        assertEquals(2, controller.lister(jeton("ANNE@eseo.fr")).size());
    }

    @Test
    void metAJourLesCoordonneesDunCollegue() {
        var reponse = controller.mettreAJour(jeton("anne@eseo.fr"), idPaul,
                new CoordonneesRequest(" Paul.Nouveau@eseo.fr ", " 0102030405 "));

        assertEquals(200, reponse.getStatusCode().value());
        assertEquals("paul.nouveau@eseo.fr", reponse.getBody().getEmail());
        assertEquals("0102030405", reponse.getBody().getTelephone());
    }

    @Test
    void refuseUnContactDUneAutreEcole() {
        assertThrows(IllegalArgumentException.class, () -> controller.mettreAJour(
                jeton("anne@eseo.fr"), idAutreEcole,
                new CoordonneesRequest("x@autre.fr", null)));
    }

    @Test
    void refuseLeDoublonEtLaModificationDeSonPropreEmail() {
        assertEquals(409, controller.mettreAJour(jeton("anne@eseo.fr"), idPaul,
                new CoordonneesRequest("anne@eseo.fr", null)).getStatusCode().value());

        Long idAnne = contacts.findByEmailIgnoreCase("anne@eseo.fr").get(0).getId();
        assertThrows(IllegalArgumentException.class, () -> controller.mettreAJour(
                jeton("anne@eseo.fr"), idAnne, new CoordonneesRequest("autre@eseo.fr", null)));
        assertEquals(200, controller.mettreAJour(jeton("anne@eseo.fr"), idAnne,
                new CoordonneesRequest("anne@eseo.fr", "0600000000")).getStatusCode().value());
    }

    @Test
    void refuseUnJetonInconnuOuUnEmailInvalide() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.lister(jeton("inconnu@example.com")));
        assertThrows(IllegalArgumentException.class, () -> controller.mettreAJour(
                jeton("anne@eseo.fr"), idPaul, new CoordonneesRequest("pas-un-email", null)));
    }
}