package fr.eseo.sigl.alterneo.apprentis.moi;

import java.time.LocalDate;

public record MonExamen(Long id, String libelle, LocalDate dateDebut, LocalDate dateFin) { }