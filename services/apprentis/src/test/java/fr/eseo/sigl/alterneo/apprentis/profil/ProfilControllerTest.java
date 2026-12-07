package fr.eseo.sigl.alterneo.apprentis.profil;

import static org.junit.jupiter.api.Assertions.*;

import fr.eseo.sigl.alterneo.apprentis.apprenti.*;
import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.jwt.Jwt;

@DataJpaTest
class ProfilControllerTest {

    @Autowired private ProfilRepository profils;
    @Autowired private ApprentiRepository apprentis;
    @Autowired private EcoleRepository ecoles;

    private void creerApprenti(String email) {
        Ecole ecole = ecoles.save(new Ecole("ESEO", "Angers"));
        var demande = new ApprentiRequest("Martin", "Lea", email,
                LocalDate.of(2004, 5, 10), TypeContrat.APPRENTISSAGE,
                LocalDate.of(2026, 9, 1), LocalDate.of(2029, 8, 31),
                "Informatique", ecole.getId());
        apprentis.save(new Apprenti(demande, ecole));
    }

    private Jwt jeton(String email) {
        return Jwt.withTokenValue("jeton").header("alg", "none")
                .claim("email", email).build();
    }

    @Test
    void completeLeProfilPuisLeRemplace() {
        creerApprenti("lea@example.com");
        var controller = new ProfilController(profils);

        var reponse = controller.mettreAJour(jeton("LEA@example.com"), new ProfilRequest(
                Arrays.asList("Java ", "Java", " ", null, "Spring"), List.of("Docker")));
        assertEquals(Set.of("Java", "Spring"), reponse.competences());
        assertEquals(Set.of("Docker"), reponse.technologies());

        controller.mettreAJour(jeton("lea@example.com"),
                new ProfilRequest(List.of("SQL"), List.of()));
        var relu = controller.consulter(jeton("lea@example.com"));
        assertEquals(Set.of("SQL"), relu.competences());
        assertTrue(relu.technologies().isEmpty());
        assertEquals(1, profils.count());
    }

    @Test
    void renvoieUnProfilVideTantQuIlNexistePas() {
        creerApprenti("lea@example.com");
        var relu = new ProfilController(profils).consulter(jeton("lea@example.com"));

        assertTrue(relu.competences().isEmpty());
        assertTrue(relu.technologies().isEmpty());
    }

    @Test
    void refuseUnJetonSansEmailOuUnApprentiInconnu() {
        var controller = new ProfilController(profils);
        Jwt sansEmail = Jwt.withTokenValue("jeton").header("alg", "none")
                .claim("sub", "x").build();

        assertThrows(IllegalArgumentException.class, () -> controller.consulter(sansEmail));
        assertThrows(IllegalArgumentException.class,
                () -> controller.consulter(jeton("inconnu@example.com")));
    }
}