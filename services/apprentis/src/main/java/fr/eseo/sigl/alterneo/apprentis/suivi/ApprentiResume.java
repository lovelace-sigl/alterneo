package fr.eseo.sigl.alterneo.apprentis.suivi;

import java.time.LocalDate;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;

public record ApprentiResume(
        Long id, String nom, String prenom, String email,
        String typeContrat, LocalDate dateDebut, LocalDate dateFin,
        String serviceAccueil, String ecole) {

    public static ApprentiResume de(Apprenti a) {
        return new ApprentiResume(a.getId(), a.getNom(), a.getPrenom(), a.getEmail(),
                a.getTypeContrat().name(), a.getDateDebut(), a.getDateFin(),
                a.getServiceAccueil(), a.getEcole().getNom());
    }
}