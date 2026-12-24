package fr.eseo.sigl.alterneo.apprentis.suiviecole;

import static org.junit.jupiter.api.Assertions.*;

import fr.eseo.sigl.alterneo.apprentis.apprenti.*;
import fr.eseo.sigl.alterneo.apprentis.calendrier.*;
import fr.eseo.sigl.alterneo.apprentis.contact.*;
import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;
import fr.eseo.sigl.alterneo.apprentis.examen.*;
import java.time.LocalDate;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.jwt.Jwt;

@DataJpaTest
class SuiviEcoleControllerTest {

    @Autowired private EcoleConnecteeRepository connectes;
    @Autowired private ApprentisEcoleRepository parEcole;
    @Autowired private ContactRepository contacts;
    @Autowired private ApprentiRepository apprentis;
    @Autowired private CalendrierRepository calendrier;
    @Autowired private ExamenRepository examens;
    @Autowired private EcoleRepository ecoles;

    private SuiviEcoleController controller;
    private Ecole eseo;
    private Ecole autre;
    private Apprenti lea;
    private Apprenti zoe;

    private Apprenti apprenti(String nom, String email, Ecole ecole) {
        var demande = new ApprentiRequest(nom, "Test", email, LocalDate.of(2004, 5, 10),
                TypeContrat.APPRENTISSAGE, LocalDate.of(2026, 9, 1), LocalDate.of(2029, 8, 31),
                "Informatique", ecole.getId());
        return apprentis.save(new Apprenti(demande, ecole));
    }

    private void contact(String email, Ecole ecole) {
        contacts.save(new ContactEcole(new ContactRequest("Leroy", "Anne", email, null,
                TypeContact.TUTEUR_PEDAGOGIQUE), ecole));
    }

    private Jwt jeton(String email) {
        return Jwt.withTokenValue("jeton").header("alg", "none").claim("email", email).build();
    }

    @BeforeEach
    void preparer() {
        eseo = ecoles.save(new Ecole("ESEO", "Angers"));
        autre = ecoles.save(new Ecole("Autre école", "Nantes"));
        contact("anne@eseo.fr", eseo);
        contact("zed@autre.fr", autre);

        lea = apprenti("Martin", "lea@example.com", eseo);
        apprenti("Bernard", "max@example.com", eseo);
        zoe = apprenti("Zed", "zoe@example.com", autre);

        calendrier.save(new PeriodeAlternance(new CalendrierRequest(TypePeriode.ECOLE,
                LocalDate.of(2026, 9, 7), LocalDate.of(2026, 9, 18)), lea));
        examens.save(new PeriodeExamen(new ExamenRequest("Partiels S5",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5)), lea));

        controller = new SuiviEcoleController(connectes, parEcole, calendrier, examens);
    }

    @Test
    void listeSeulementLesApprentisDeMonEcole() {
        var liste = controller.lister(jeton("ANNE@eseo.fr"));

        assertEquals(2, liste.size());
        assertEquals("Bernard", liste.get(0).nom());
        assertEquals("Martin", liste.get(1).nom());
    }

    @Test
    void afficheLaFicheAvecCalendrierEtExamens() {
        var fiche = controller.fiche(jeton("anne@eseo.fr"), lea.getId());

        assertEquals("lea@example.com", fiche.apprenti().email());
        assertEquals("ECOLE", fiche.calendrier().get(0).libelle());
        assertEquals("Partiels S5", fiche.examens().get(0).libelle());
    }

    @Test
    void neRenvoiePasDeDonneesHorsSuiviPedagogique() {
        boolean dateNaissance = Arrays.stream(ApprentiPourEcole.class.getRecordComponents())
                .anyMatch(c -> c.getName().equals("dateNaissance"));
        assertFalse(dateNaissance);
        assertEquals(8, ApprentiPourEcole.class.getRecordComponents().length);
    }

    @Test
    void refuseUnApprentiDUneAutreEcole() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.fiche(jeton("anne@eseo.fr"), zoe.getId()));
    }

    @Test
    void refuseUnJetonInconnuSansEmailOuRattacheADeuxEcoles() {
        Jwt sansEmail = Jwt.withTokenValue("jeton").header("alg", "none")
                .claim("sub", "x").build();
        assertThrows(IllegalArgumentException.class,
                () -> controller.lister(jeton("inconnu@example.com")));
        assertThrows(IllegalArgumentException.class, () -> controller.lister(sansEmail));

        contact("anne@eseo.fr", autre);
        assertThrows(IllegalArgumentException.class,
                () -> controller.lister(jeton("anne@eseo.fr")));
    }
}