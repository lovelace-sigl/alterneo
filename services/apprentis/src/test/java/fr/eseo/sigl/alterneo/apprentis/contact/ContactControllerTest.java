package fr.eseo.sigl.alterneo.apprentis.contact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;

@DataJpaTest
class ContactControllerTest {

    @Autowired private ContactRepository contacts;
    @Autowired private EcoleRepository ecoles;

    @Test
    void enregistrePuisRefuseLeDoublonEtListe() {
        Long ecoleId = ecoles.save(new Ecole("ESEO", "Angers")).getId();
        var controller = new ContactController(contacts, ecoles);
        var demande = new ContactRequest("Leroy", "Anne", "anne@eseo.fr", null,
                TypeContact.RESPONSABLE_ALTERNANCE);

        assertEquals(201, controller.enregistrer(ecoleId, demande).getStatusCode().value());
        assertEquals(409, controller.enregistrer(ecoleId, demande).getStatusCode().value());
        assertEquals(1, controller.lister(ecoleId).size());
    }

    @Test
    void refuseUneEcoleInconnueOuUnChampManquant() {
        var controller = new ContactController(contacts, ecoles);
        var valide = new ContactRequest("Leroy", "Anne", "anne@eseo.fr", null,
                TypeContact.TUTEUR_PEDAGOGIQUE);
        var sansType = new ContactRequest("Leroy", "Anne", "anne@eseo.fr", null, null);

        assertThrows(IllegalArgumentException.class, () -> controller.enregistrer(999L, valide));
        assertThrows(IllegalArgumentException.class, () -> controller.enregistrer(1L, sansType));
    }
}