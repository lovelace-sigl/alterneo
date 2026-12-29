package fr.eseo.sigl.alterneo.apprentis.examen;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import fr.eseo.sigl.alterneo.apprentis.apprenti.ApprentiRepository;
import fr.eseo.sigl.alterneo.apprentis.apprenti.ApprentiRequest;
import fr.eseo.sigl.alterneo.apprentis.apprenti.TypeContrat;
import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;

@DataJpaTest
class ExamenControllerTest {

    @Autowired private ExamenRepository examens;
    @Autowired private ApprentiRepository apprentis;
    @Autowired private EcoleRepository ecoles;

    private Long apprentiId() {
        Ecole ecole = ecoles.save(new Ecole("ESEO", "Angers"));
        var demande = new ApprentiRequest("Martin", "Lea", "lea@example.com",
                LocalDate.of(2004, 5, 10), TypeContrat.APPRENTISSAGE,
                LocalDate.of(2026, 9, 1), LocalDate.of(2029, 8, 31),
                "Informatique", ecole.getId());
        return apprentis.save(new Apprenti(demande, ecole)).getId();
    }

    private ExamenRequest periode(String libelle, int jourDebut, int jourFin) {
        return new ExamenRequest(libelle,
                LocalDate.of(2026, 12, jourDebut), LocalDate.of(2026, 12, jourFin));
    }

    @Test
    void creeRefuseLeChevauchementEtListe() {
        Long id = apprentiId();
        var controller = new ExamenController(examens, apprentis);

        assertEquals(201, controller.creer(id, periode("Partiels S5", 1, 5))
                .getStatusCode().value());
        assertEquals(409, controller.creer(id, periode("Doublon", 4, 10))
                .getStatusCode().value());
        assertEquals(201, controller.creer(id, periode("Rattrapage", 8, 12))
                .getStatusCode().value());
        assertEquals(2, controller.lister(id).size());
    }

    @Test
    void modifieUnePeriodeMaisRefuseLeChevauchement() {
        Long id = apprentiId();
        var controller = new ExamenController(examens, apprentis);
        controller.creer(id, periode("Partiels S5", 1, 5));
        Long idRattrapage = controller.creer(id, periode("Rattrapage", 8, 12))
                .getBody().getId();

        var ok = controller.modifier(id, idRattrapage, periode("Rattrapage S5", 9, 13));
        assertEquals(200, ok.getStatusCode().value());
        assertEquals("Rattrapage S5", ok.getBody().getLibelle());

        assertEquals(409, controller.modifier(id, idRattrapage, periode("X", 3, 6))
                .getStatusCode().value());
    }

    @Test
    void refuseUneFinAvantLeDebutOuUnApprentiInconnu() {
        Long id = apprentiId();
        var controller = new ExamenController(examens, apprentis);

        assertThrows(IllegalArgumentException.class,
                () -> controller.creer(id, periode("Partiels", 10, 5)));
        assertThrows(IllegalArgumentException.class,
                () -> controller.creer(999L, periode("Partiels", 1, 5)));
    }
}