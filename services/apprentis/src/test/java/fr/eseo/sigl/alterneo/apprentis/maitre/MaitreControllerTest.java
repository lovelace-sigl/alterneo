package fr.eseo.sigl.alterneo.apprentis.maitre;

import static org.junit.jupiter.api.Assertions.*;

import fr.eseo.sigl.alterneo.apprentis.apprenti.*;
import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class MaitreControllerTest {

    @Autowired private MaitreRepository maitres;
    @Autowired private ApprentiRepository apprentis;
    @Autowired private EcoleRepository ecoles;

    private Apprenti apprenti(String email) {
        Ecole ecole = ecoles.save(new Ecole("ESEO", "Angers" + email));
        var demande = new ApprentiRequest("Martin", "Lea", email,
                LocalDate.of(2004, 5, 10), TypeContrat.APPRENTISSAGE,
                LocalDate.of(2026, 9, 1), LocalDate.of(2029, 8, 31),
                "Informatique", ecole.getId());
        return apprentis.save(new Apprenti(demande, ecole));
    }

    @Test
    void affecteLeMaitrePuisLeReutilise() {
        var controller = new MaitreController(maitres, apprentis);
        var a1 = apprenti("a1@example.com");
        var a2 = apprenti("a2@example.com");
        var demande = new MaitreRequest("Durand", "Paul", "paul@example.com", null, "Tech lead");

        assertEquals(201, controller.affecter(a1.getId(), demande).getStatusCode().value());
        assertEquals(200, controller.affecter(a2.getId(), demande).getStatusCode().value());
        assertEquals(1, maitres.count());
        assertEquals("paul@example.com", a1.getMaitre().getEmail());
    }

    @Test
    void refuseUnApprentiInconnuOuUnChampManquant() {
        var controller = new MaitreController(maitres, apprentis);
        var valide = new MaitreRequest("Durand", "Paul", "paul@example.com", null, "Tech lead");
        var sansNom = new MaitreRequest(" ", "Paul", "paul@example.com", null, "Tech lead");

        assertThrows(IllegalArgumentException.class, () -> controller.affecter(999L, valide));
        assertThrows(IllegalArgumentException.class, () -> controller.affecter(1L, sansNom));
    }
}