package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.stream.Stream;

import fr.eseo.sigl.alterneo.projets.projet.ProjetRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ProjetRequestTest {

    private static final LocalDate DEBUT = LocalDate.of(2027, 1, 4);
    private static final LocalDate FIN = LocalDate.of(2027, 6, 30);

    private static ProjetRequest request(String nom, String description, String client,
                                         LocalDate debut, LocalDate fin) {
        return new ProjetRequest(nom, description, client, debut, fin);
    }

    @Test
    void valider_shouldAccept_whenRequestIsComplete() {
        assertDoesNotThrow(() -> request("Projet", "Description", "ESEO", DEBUT, FIN).valider());
    }

    @Test
    void valider_shouldAccept_whenDescriptionIsNull() {
        assertDoesNotThrow(() -> request("Projet", null, "ESEO", DEBUT, FIN).valider());
    }

    @Test
    void valider_shouldAccept_whenDatesAreEqual() {
        assertDoesNotThrow(() -> request("Projet", null, "ESEO", DEBUT, DEBUT).valider());
    }

    static Stream<Arguments> requetesInvalides() {
        return Stream.of(
                Arguments.of(request(null, null, "ESEO", DEBUT, FIN),
                        "Le champ nom est obligatoire"),
                Arguments.of(request("   ", null, "ESEO", DEBUT, FIN),
                        "Le champ nom est obligatoire"),
                Arguments.of(request("a".repeat(151), null, "ESEO", DEBUT, FIN),
                        "Le champ nom ne doit pas dépasser 150 caractères"),
                Arguments.of(request("Projet", null, null, DEBUT, FIN),
                        "Le champ client est obligatoire"),
                Arguments.of(request("Projet", null, "   ", DEBUT, FIN),
                        "Le champ client est obligatoire"),
                Arguments.of(request("Projet", null, "a".repeat(151), DEBUT, FIN),
                        "Le champ client ne doit pas dépasser 150 caractères"),
                Arguments.of(request("Projet", "a".repeat(2001), "ESEO", DEBUT, FIN),
                        "Le champ description ne doit pas dépasser 2000 caractères"),
                Arguments.of(request("Projet", null, "ESEO", null, FIN),
                        "Le champ dateDebut est obligatoire"),
                Arguments.of(request("Projet", null, "ESEO", DEBUT, null),
                        "Le champ dateFin est obligatoire"),
                Arguments.of(request("Projet", null, "ESEO", FIN, DEBUT),
                        "La date de fin doit être postérieure ou égale à la date de début")
        );
    }

    @ParameterizedTest
    @MethodSource("requetesInvalides")
    void valider_shouldThrow_whenRequestIsInvalid(ProjetRequest request, String message) {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, request::valider);

        assertEquals(message, exception.getMessage());
    }
}