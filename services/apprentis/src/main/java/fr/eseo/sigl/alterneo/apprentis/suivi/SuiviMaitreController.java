package fr.eseo.sigl.alterneo.apprentis.suivi;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import fr.eseo.sigl.alterneo.apprentis.apprenti.ApprentiRepository;
import fr.eseo.sigl.alterneo.apprentis.calendrier.CalendrierRepository;
import fr.eseo.sigl.alterneo.apprentis.examen.ExamenRepository;
import fr.eseo.sigl.alterneo.apprentis.maitre.MaitreApprentissage;
import fr.eseo.sigl.alterneo.apprentis.maitre.MaitreRepository;

@RestController
@RequestMapping("/api/apprentis/mes-apprentis")
@PreAuthorize("hasRole('MAITRE_APPRENTISSAGE')")
public class SuiviMaitreController {

    private final MaitreRepository maitres;
    private final ApprentiRepository apprentis;
    private final CalendrierRepository calendrier;
    private final ExamenRepository examens;

    public SuiviMaitreController(MaitreRepository maitres, ApprentiRepository apprentis,
                                 CalendrierRepository calendrier, ExamenRepository examens) {
        this.maitres = maitres;
        this.apprentis = apprentis;
        this.calendrier = calendrier;
        this.examens = examens;
    }

    @GetMapping
    public List<ApprentiResume> lister(@AuthenticationPrincipal Jwt jwt) {
        MaitreApprentissage maitre = monMaitre(jwt);
        return apprentis.findByMaitreIdOrderByNom(maitre.getId()).stream()
                .map(ApprentiResume::de)
                .toList();
    }

    @GetMapping("/{id}")
    public FicheApprentiResponse fiche(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        MaitreApprentissage maitre = monMaitre(jwt);
        // Un apprenti d'un autre maître est traité comme inexistant.
        Apprenti apprenti = apprentis.findByIdAndMaitreId(id, maitre.getId())
                .orElseThrow(() -> new IllegalArgumentException("Apprenti inconnu"));

        List<PeriodeDto> periodes = calendrier.findByApprentiIdOrderByDateDebut(id).stream()
                .map(p -> new PeriodeDto(p.getType().name(), p.getDateDebut(), p.getDateFin()))
                .toList();
        List<PeriodeDto> exams = examens.findByApprentiIdOrderByDateDebut(id).stream()
                .map(p -> new PeriodeDto(p.getLibelle(), p.getDateDebut(), p.getDateFin()))
                .toList();

        return new FicheApprentiResponse(ApprentiResume.de(apprenti), periodes, exams);
    }

    /** Le maître est identifié par l'e-mail de son jeton, jamais par un paramètre. */
    private MaitreApprentissage monMaitre(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Le jeton ne contient pas d'e-mail");
        }
        return maitres.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucun maître d'apprentissage avec cet e-mail"));
    }
}