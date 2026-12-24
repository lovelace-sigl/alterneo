package fr.eseo.sigl.alterneo.apprentis.moi;

import java.time.LocalDate;

import fr.eseo.sigl.alterneo.apprentis.calendrier.TypePeriode;

public record MonPeriodeCalendrier(Long id, TypePeriode type, LocalDate dateDebut, LocalDate dateFin) { }