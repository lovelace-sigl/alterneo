package fr.eseo.sigl.alterneo.apprentis.ecole;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class EcoleControllerTest {

    @Autowired
    private EcoleRepository repository;

    @Test
    void creeUneFoisPuisReutiliseEtRetrouve() {
        EcoleController controller = new EcoleController(repository);

        var premiere = controller.enregistrer(new EcoleRequest("ESEO", "Angers"));
        var seconde = controller.enregistrer(new EcoleRequest(" eseo ", "ANGERS"));

        assertEquals(201, premiere.getStatusCode().value());
        assertEquals(200, seconde.getStatusCode().value());
        assertEquals(1, repository.count());
        assertEquals(1, controller.rechercher("es").size());
    }

    @Test
    void refuseUnNomVide() {
        EcoleController controller = new EcoleController(repository);

        assertThrows(IllegalArgumentException.class,
                () -> controller.enregistrer(new EcoleRequest(" ", "Angers")));
    }
}