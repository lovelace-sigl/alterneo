package fr.eseo.sigl.alterneo.apprentis.calendrier;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CalendrierCsvParserTest {

    @Test
    void litLesLignesEnIgnorantEnTeteEtLignesVides() {
        var periodes = CalendrierCsvParser.lire(
                "type;debut;fin\nECOLE;2026-09-07;2026-09-18\n\nentreprise;2026-09-21;2026-10-30\n");

        assertEquals(2, periodes.size());
        assertEquals(TypePeriode.ECOLE, periodes.get(0).type());
        assertEquals(TypePeriode.ENTREPRISE, periodes.get(1).type());
    }

    @Test
    void indiqueLeNumeroDeLigneInvalide() {
        var erreur = assertThrows(IllegalArgumentException.class,
                () -> CalendrierCsvParser.lire("ECOLE;2026-09-07;2026-09-18\nECOLE;pas-une-date;2026-10-30"));

        assertTrue(erreur.getMessage().startsWith("Ligne 2"));
        assertThrows(IllegalArgumentException.class, () -> CalendrierCsvParser.lire("ECOLE;2026-09-07"));
    }
}