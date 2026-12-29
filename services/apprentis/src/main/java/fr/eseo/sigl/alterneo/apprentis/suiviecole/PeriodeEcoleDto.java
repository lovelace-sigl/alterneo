package fr.eseo.sigl.alterneo.apprentis.suiviecole;

import java.time.LocalDate;

/** « libelle » vaut ECOLE ou ENTREPRISE pour le calendrier, le nom de l'examen pour les examens. */
public record PeriodeEcoleDto(String libelle, LocalDate dateDebut, LocalDate dateFin) { }