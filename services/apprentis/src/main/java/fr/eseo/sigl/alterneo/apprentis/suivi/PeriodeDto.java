package fr.eseo.sigl.alterneo.apprentis.suivi;

import java.time.LocalDate;

/** Une période du calendrier ou des examens : « libelle » vaut ECOLE/ENTREPRISE ou le nom de l'examen. */
public record PeriodeDto(String libelle, LocalDate dateDebut, LocalDate dateFin) { }