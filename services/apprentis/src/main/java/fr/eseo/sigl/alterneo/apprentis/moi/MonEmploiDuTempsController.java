package fr.eseo.sigl.alterneo.apprentis.moi;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import fr.eseo.sigl.alterneo.apprentis.calendrier.CalendrierRepository;
import fr.eseo.sigl.alterneo.apprentis.examen.ExamenRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/apprentis/moi")
@PreAuthorize("hasRole('APPRENTI')")
public class MonEmploiDuTempsController {

    private final ApprentiConnecteRepository connectes;
    private final CalendrierRepository calendrier;
    private final ExamenRepository examens;

    public MonEmploiDuTempsController(ApprentiConnecteRepository connectes,
                                      CalendrierRepository calendrier,
                                      ExamenRepository examens) {
        this.connectes = connectes;
        this.calendrier = calendrier;
        this.examens = examens;
    }

    @GetMapping("/calendrier")
    public List<MonPeriodeCalendrier> monCalendrier(@AuthenticationPrincipal Jwt jwt) {
        Long id = apprentiConnecte(jwt).getId();
        return calendrier.findByApprentiIdOrderByDateDebut(id).stream()
                .map(p -> new MonPeriodeCalendrier(
                        p.getId(), p.getType(), p.getDateDebut(), p.getDateFin()))
                .toList();
    }

    @GetMapping("/examens")
    public List<MonExamen> mesExamens(@AuthenticationPrincipal Jwt jwt) {
        Long id = apprentiConnecte(jwt).getId();
        return examens.findByApprentiIdOrderByDateDebut(id).stream()
                .map(p -> new MonExamen(
                        p.getId(), p.getLibelle(), p.getDateDebut(), p.getDateFin()))
                .toList();
    }

    /** L'apprenti est identifié par l'e-mail de son jeton, jamais par un paramètre. */
    private Apprenti apprentiConnecte(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune fiche apprenti");
        }
        return connectes.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aucune fiche apprenti pour ce compte"));
    }
}