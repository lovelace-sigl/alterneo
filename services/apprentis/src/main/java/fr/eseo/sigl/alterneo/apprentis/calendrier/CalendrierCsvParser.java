package fr.eseo.sigl.alterneo.apprentis.calendrier;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public final class CalendrierCsvParser {

    private CalendrierCsvParser() { }

    /** Lit un contenu CSV « type;debut;fin ». L'en-tête et les lignes vides sont ignorés. */
    public static List<CalendrierRequest> lire(String contenu) {
        List<CalendrierRequest> resultat = new ArrayList<>();
        String[] lignes = contenu.replace("\uFEFF", "").split("\\R");

        for (int i = 0; i < lignes.length; i++) {
            String ligne = lignes[i].trim();
            if (ligne.isEmpty() || (i == 0 && ligne.toLowerCase().startsWith("type"))) {
                continue;
            }
            String[] colonnes = ligne.split(";");
            if (colonnes.length != 3) {
                throw new IllegalArgumentException(
                        "Ligne " + (i + 1) + " : 3 colonnes attendues (type;debut;fin)");
            }
            try {
                resultat.add(new CalendrierRequest(
                        TypePeriode.valueOf(colonnes[0].trim().toUpperCase()),
                        LocalDate.parse(colonnes[1].trim()),
                        LocalDate.parse(colonnes[2].trim())));
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "Ligne " + (i + 1) + " invalide (type ECOLE/ENTREPRISE, dates AAAA-MM-JJ)");
            }
        }
        return resultat;
    }
}