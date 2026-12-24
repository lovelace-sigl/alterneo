package fr.eseo.sigl.alterneo.apprentis.apprenti;

import java.time.LocalDate;

public record ApprentiRequest(
        String nom, String prenom, String email, LocalDate dateNaissance,
        TypeContrat typeContrat, LocalDate dateDebut, LocalDate dateFin,
        String serviceAccueil, Long ecoleId) { }