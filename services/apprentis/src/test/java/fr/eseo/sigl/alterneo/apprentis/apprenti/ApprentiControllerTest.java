package fr.eseo.sigl.alterneo.apprentis.apprenti;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;

@DataJpaTest
class ApprentiControllerTest {

    @Autowired
    private ApprentiRepository apprentis;

    @Autowired
    private EcoleRepository ecoles;

    private ApprentiRequest demande(LocalDate fin, Long ecoleId) {
        return new ApprentiRequest("Martin", "Lea", "lea@example.com",
                LocalDate.of(2004, 5, 10), TypeContrat.APPRENTISSAGE,
                LocalDate.of(2026, 9, 1), fin, "Informatique", ecoleId);
    }

    @Test
    void enregistrePuisRefuseLeDoublon() {
        Long id = ecoles.save(new Ecole("ESEO", "Angers")).getId();
        var controller = new ApprentiController(apprentis, ecoles);
        var demande = demande(LocalDate.of(2029, 8, 31), id);

        assertEquals(201, controller.enregistrer(demande).getStatusCode().value());
        assertEquals(409, controller.enregistrer(demande).getStatusCode().value());
        assertEquals(1, apprentis.count());
    }

    @Test
    void refuseUneFinAvantLeDebut() {
        var controller = new ApprentiController(apprentis, ecoles);

        assertThrows(IllegalArgumentException.class,
                () -> controller.enregistrer(demande(LocalDate.of(2025, 1, 1), 1L)));
    }
}