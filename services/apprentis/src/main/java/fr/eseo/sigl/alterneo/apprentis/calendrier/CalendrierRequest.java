package fr.eseo.sigl.alterneo.apprentis.calendrier;

import java.time.LocalDate;

public record CalendrierRequest(TypePeriode type, LocalDate dateDebut, LocalDate dateFin) { }