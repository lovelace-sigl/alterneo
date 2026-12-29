package fr.eseo.sigl.alterneo.apprentis.calendrier;

import static org.junit.jupiter.api.Assertions.*;

import fr.eseo.sigl.alterneo.apprentis.apprenti.*;
import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.mock.web.MockMultipartFile;

@DataJpaTest
class CalendrierControllerTest {

    @Autowired private CalendrierRepository calendrier;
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

    private MockMultipartFile fichier(String contenu) {
        return new MockMultipartFile("fichier", "calendrier.csv", "text/csv",
                contenu.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void importeUnCsvPuisRefuseUnImportQuiSeChevauche() throws Exception {
        Long id = apprentiId();
        var controller = new CalendrierController(calendrier, apprentis);

        var reponse = controller.importer(id, fichier(
                "type;debut;fin\nECOLE;2026-09-07;2026-09-18\nENTREPRISE;2026-09-21;2026-10-30"));
        assertEquals(201, reponse.getStatusCode().value());
        assertEquals(2, calendrier.count());

        assertThrows(IllegalArgumentException.class, () -> controller.importer(id,
                fichier("ECOLE;2026-11-02;2026-11-06\nECOLE;2026-10-20;2026-10-25")));
        assertEquals(2, calendrier.count());
    }

    @Test
    void ajouteUnePeriodeMaisRefuseLeChevauchement() {
        Long id = apprentiId();
        var controller = new CalendrierController(calendrier, apprentis);
        var debut = LocalDate.of(2026, 9, 7);

        assertEquals(201, controller.ajouter(id,
                new CalendrierRequest(TypePeriode.ECOLE, debut, debut.plusDays(11)))
                .getStatusCode().value());
        assertEquals(409, controller.ajouter(id,
                new CalendrierRequest(TypePeriode.ENTREPRISE, debut.plusDays(5), debut.plusDays(20)))
                .getStatusCode().value());
        assertEquals(1, controller.lister(id).size());
    }

    @Test
    void refuseUneFinAvantLeDebutOuUnApprentiInconnu() {
        Long id = apprentiId();
        var controller = new CalendrierController(calendrier, apprentis);
        var debut = LocalDate.of(2026, 9, 7);

        assertThrows(IllegalArgumentException.class, () -> controller.ajouter(id,
                new CalendrierRequest(TypePeriode.ECOLE, debut, debut.minusDays(1))));
        assertThrows(IllegalArgumentException.class, () -> controller.ajouter(999L,
                new CalendrierRequest(TypePeriode.ECOLE, debut, debut.plusDays(1))));
    }
}