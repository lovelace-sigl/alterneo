package fr.eseo.sigl.alterneo.apprentis.suivi;

import static org.junit.jupiter.api.Assertions.*;

import fr.eseo.sigl.alterneo.apprentis.apprenti.*;
import fr.eseo.sigl.alterneo.apprentis.calendrier.*;
import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;
import fr.eseo.sigl.alterneo.apprentis.examen.*;
import fr.eseo.sigl.alterneo.apprentis.maitre.*;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.jwt.Jwt;

@DataJpaTest
class SuiviMaitreControllerTest {

    @Autowired private MaitreRepository maitres;
    @Autowired private ApprentiRepository apprentis;
    @Autowired private EcoleRepository ecoles;
    @Autowired private CalendrierRepository calendrier;
    @Autowired private ExamenRepository examens;

    private SuiviMaitreController controller;
    private Apprenti lea;
    private Apprenti tom;

    private Apprenti apprenti(String nom, String email, Ecole ecole, MaitreApprentissage maitre) {
        var demande = new ApprentiRequest(nom, "Test", email, LocalDate.of(2004, 5, 10),
                TypeContrat.APPRENTISSAGE, LocalDate.of(2026, 9, 1), LocalDate.of(2029, 8, 31),
                "Informatique", ecole.getId());
        Apprenti a = new Apprenti(demande, ecole);
        a.setMaitre(maitre);
        return apprentis.save(a);
    }

    @BeforeEach
    void preparer() {
        Ecole ecole = ecoles.save(new Ecole("ESEO", "Angers"));
        MaitreApprentissage paul = maitres.save(new MaitreApprentissage(
                new MaitreRequest("Durand", "Paul", "paul@example.com", null, "Tech lead")));
        MaitreApprentissage anne = maitres.save(new MaitreApprentissage(
                new MaitreRequest("Leroy", "Anne", "anne@example.com", null, "Manager")));

        lea = apprenti("Martin", "lea@example.com", ecole, paul);
        tom = apprenti("Bernard", "tom@example.com", ecole, anne);

        calendrier.save(new PeriodeAlternance(new CalendrierRequest(TypePeriode.ECOLE,
                LocalDate.of(2026, 9, 7), LocalDate.of(2026, 9, 18)), lea));
        examens.save(new PeriodeExamen(new ExamenRequest("Partiels S5",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5)), lea));

        controller = new SuiviMaitreController(maitres, apprentis, calendrier, examens);
    }

    private Jwt jeton(String email) {
        return Jwt.withTokenValue("jeton").header("alg", "none").claim("email", email).build();
    }

    @Test
    void listeSeulementSesApprentis() {
        var liste = controller.lister(jeton("PAUL@example.com"));

        assertEquals(1, liste.size());
        assertEquals("Martin", liste.get(0).nom());
        assertEquals("ESEO", liste.get(0).ecole());
    }

    @Test
    void afficheLaFicheAvecCalendrierEtExamens() {
        var fiche = controller.fiche(jeton("paul@example.com"), lea.getId());

        assertEquals("lea@example.com", fiche.apprenti().email());
        assertEquals(1, fiche.calendrier().size());
        assertEquals("ECOLE", fiche.calendrier().get(0).libelle());
        assertEquals("Partiels S5", fiche.examens().get(0).libelle());
    }

    @Test
    void refuseUnApprentiDUnAutreMaitre() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.fiche(jeton("paul@example.com"), tom.getId()));
    }

    @Test
    void refuseUnJetonSansEmailOuUnMaitreInconnu() {
        Jwt sansEmail = Jwt.withTokenValue("jeton").header("alg", "none")
                .claim("sub", "x").build();

        assertThrows(IllegalArgumentException.class, () -> controller.lister(sansEmail));
        assertThrows(IllegalArgumentException.class,
                () -> controller.lister(jeton("inconnu@example.com")));
    }
}