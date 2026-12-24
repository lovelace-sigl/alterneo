package fr.eseo.sigl.alterneo.apprentis.suiviecole;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import fr.eseo.sigl.alterneo.apprentis.calendrier.CalendrierRepository;
import fr.eseo.sigl.alterneo.apprentis.contact.ContactEcole;
import fr.eseo.sigl.alterneo.apprentis.examen.ExamenRepository;

@RestController
@RequestMapping("/api/apprentis/mon-ecole/apprentis")
@PreAuthorize("hasRole('ECOLE')")
public class SuiviEcoleController {

    private final EcoleConnecteeRepository contacts;
    private final ApprentisEcoleRepository apprentis;
    private final CalendrierRepository calendrier;
    private final ExamenRepository examens;

    public SuiviEcoleController(EcoleConnecteeRepository contacts,
                                ApprentisEcoleRepository apprentis,
                                CalendrierRepository calendrier,
                                ExamenRepository examens) {
        this.contacts = contacts;
        this.apprentis = apprentis;
        this.calendrier = calendrier;
        this.examens = examens;
    }

    @GetMapping
    public List<ApprentiPourEcole> lister(@AuthenticationPrincipal Jwt jwt) {
        return apprentis.findByEcoleIdOrderByNom(monEcoleId(jwt)).stream()
                .map(ApprentiPourEcole::de)
                .toList();
    }

    @GetMapping("/{id}")
    public FicheApprentiEcole fiche(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        // Un apprenti d'une autre école est traité comme inexistant.
        Apprenti apprenti = apprentis.findByIdAndEcoleId(id, monEcoleId(jwt))
                .orElseThrow(() -> new IllegalArgumentException("Apprenti inconnu"));

        List<PeriodeEcoleDto> periodes = calendrier.findByApprentiIdOrderByDateDebut(id).stream()
                .map(p -> new PeriodeEcoleDto(p.getType().name(), p.getDateDebut(), p.getDateFin()))
                .toList();
        List<PeriodeEcoleDto> exams = examens.findByApprentiIdOrderByDateDebut(id).stream()
                .map(p -> new PeriodeEcoleDto(p.getLibelle(), p.getDateDebut(), p.getDateFin()))
                .toList();

        return new FicheApprentiEcole(ApprentiPourEcole.de(apprenti), periodes, exams);
    }

    /** L'école de l'utilisateur est celle dont il est un contact enregistré (R03). */
    private Long monEcoleId(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Le jeton ne contient pas d'e-mail");
        }
        List<Long> ecoles = contacts.findByEmailIgnoreCase(email.trim()).stream()
                .map(ContactEcole::getEcole)
                .map(e -> e.getId())
                .distinct()
                .toList();
        if (ecoles.isEmpty()) {
            throw new IllegalArgumentException("Aucun contact d'école avec cet e-mail");
        }
        if (ecoles.size() > 1) {
            throw new IllegalArgumentException("Cet e-mail est rattaché à plusieurs écoles");
        }
        return ecoles.get(0);
    }
}