package fr.eseo.sigl.alterneo.apprentis.suiviecole;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import java.time.LocalDate;

/** Ce que l'école voit d'un apprenti : le strict nécessaire au suivi pédagogique. */
public record ApprentiPourEcole(
        Long id, String nom, String prenom, String email,
        String typeContrat, LocalDate dateDebut, LocalDate dateFin, String serviceAccueil) {

    public static ApprentiPourEcole de(Apprenti a) {
        return new ApprentiPourEcole(a.getId(), a.getNom(), a.getPrenom(), a.getEmail(),
                a.getTypeContrat().name(), a.getDateDebut(), a.getDateFin(),
                a.getServiceAccueil());
    }
}