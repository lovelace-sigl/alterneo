package fr.eseo.sigl.alterneo.apprentis.examen;

import java.time.LocalDate;

public record ExamenRequest(String libelle, LocalDate dateDebut, LocalDate dateFin) { }