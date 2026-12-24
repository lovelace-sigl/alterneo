package fr.eseo.sigl.alterneo.apprentis.moi;

import static org.junit.jupiter.api.Assertions.*;

import fr.eseo.sigl.alterneo.apprentis.apprenti.*;
import fr.eseo.sigl.alterneo.apprentis.calendrier.*;
import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;
import fr.eseo.sigl.alterneo.apprentis.examen.*;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

@DataJpaTest
class MonEmploiDuTempsControllerTest {

    @Autowired private ApprentiConnecteRepository connectes;
    @Autowired private CalendrierRepository calendrier;
    @Autowired private ExamenRepository examens;
    @Autowired private ApprentiRepository apprentis;
    @Autowired private EcoleRepository ecoles;

    private MonEmploiDuTempsController controller;
    private Apprenti lea;
    private Apprenti tom;

    private Apprenti apprenti(String email, Ecole ecole) {
        var demande = new ApprentiRequest("Test", "Apprenti", email, LocalDate.of(2004, 5, 10),
                TypeContrat.APPRENTISSAGE, LocalDate.of(2026, 9, 1), LocalDate.of(2029, 8, 31),
                "Informatique", ecole.getId());
        return apprentis.save(new Apprenti(demande, ecole));
    }

    private Jwt jeton(String email) {
        return Jwt.withTokenValue("jeton").header("alg", "none").claim("email", email).build();
    }

    @BeforeEach
    void preparer() {
        Ecole ecole = ecoles.save(new Ecole("ESEO", "Angers"));
        lea = apprenti("lea@example.com", ecole);
        tom = apprenti("tom@example.com", ecole);
        controller = new MonEmploiDuTempsController(connectes, calendrier, examens);
    }

    private void periode(Apprenti a, TypePeriode type, LocalDate debut, LocalDate fin) {
        calendrier.save(new PeriodeAlternance(new CalendrierRequest(type, debut, fin), a));
    }

    @Test
    void renvoieMonCalendrierTrieSansDonneesPersonnelles() {
        // Saisi volontairement dans le désordre.
        periode(lea, TypePeriode.ECOLE, LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 15));
        periode(lea, TypePeriode.ENTREPRISE, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 18));

        var liste = controller.monCalendrier(jeton("LEA@example.com"));

        assertEquals(2, liste.size());
        assertEquals(TypePeriode.ENTREPRISE, liste.get(0).type());
        assertEquals(LocalDate.of(2026, 12, 7), liste.get(0).dateDebut());
        assertNotNull(liste.get(0).id());
        assertEquals(TypePeriode.ECOLE, liste.get(1).type());
        // Seulement id, type, dateDebut, dateFin : aucune donnée de l'apprenti.
        assertEquals(4, MonPeriodeCalendrier.class.getRecordComponents().length);
    }

    @Test
    void renvoieMesExamensTries() {
        examens.save(new PeriodeExamen(new ExamenRequest("Rattrapage",
                LocalDate.of(2027, 1, 11), LocalDate.of(2027, 1, 15)), lea));
        examens.save(new PeriodeExamen(new ExamenRequest("Partiels S9",
                LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 18)), lea));

        var liste = controller.mesExamens(jeton("lea@example.com"));

        assertEquals(2, liste.size());
        assertEquals("Partiels S9", liste.get(0).libelle());
        assertEquals("Rattrapage", liste.get(1).libelle());
        assertEquals(4, MonExamen.class.getRecordComponents().length);
    }

    @Test
    void renvoieUneListeVideQuandRienNEstSaisi() {
        assertTrue(controller.monCalendrier(jeton("lea@example.com")).isEmpty());
        assertTrue(controller.mesExamens(jeton("lea@example.com")).isEmpty());
    }

    @Test
    void neMontrePasLesDonneesDUnAutreApprenti() {
        periode(tom, TypePeriode.ECOLE, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 18));
        examens.save(new PeriodeExamen(new ExamenRequest("Partiels de Tom",
                LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 18)), tom));

        assertTrue(controller.monCalendrier(jeton("lea@example.com")).isEmpty());
        assertTrue(controller.mesExamens(jeton("lea@example.com")).isEmpty());
        assertEquals(1, controller.monCalendrier(jeton("tom@example.com")).size());
    }

    @Test
    void renvoie404SansFicheApprentiOuSansEmail() {
        var inconnu = assertThrows(ResponseStatusException.class,
                () -> controller.monCalendrier(jeton("inconnu@example.com")));
        assertEquals(404, inconnu.getStatusCode().value());

        Jwt sansEmail = Jwt.withTokenValue("jeton").header("alg", "none")
                .claim("sub", "x").build();
        var absent = assertThrows(ResponseStatusException.class,
                () -> controller.mesExamens(sansEmail));
        assertEquals(404, absent.getStatusCode().value());
    }
}