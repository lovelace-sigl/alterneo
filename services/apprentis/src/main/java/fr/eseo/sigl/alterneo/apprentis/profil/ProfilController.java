package fr.eseo.sigl.alterneo.apprentis.profil;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;

@RestController
@RequestMapping("/api/apprentis/moi/profil")
@PreAuthorize("hasRole('APPRENTI')")
public class ProfilController {

    private static final int MAX_ELEMENTS = 50;

    private final ProfilRepository profils;

    public ProfilController(ProfilRepository profils) {
        this.profils = profils;
    }

    @GetMapping
    public ProfilResponse consulter(@AuthenticationPrincipal Jwt jwt) {
        Apprenti apprenti = apprentiConnecte(jwt);
        return profils.findByApprentiId(apprenti.getId())
                .map(p -> new ProfilResponse(p.getCompetences(), p.getTechnologies()))
                .orElseGet(() -> new ProfilResponse(Set.of(), Set.of()));
    }

    @PutMapping
    public ProfilResponse mettreAJour(
            @AuthenticationPrincipal Jwt jwt, @RequestBody ProfilRequest r) {

        Apprenti apprenti = apprentiConnecte(jwt);
        Set<String> competences = nettoyer(r.competences());
        Set<String> technologies = nettoyer(r.technologies());

        ProfilApprenti profil = profils.findByApprentiId(apprenti.getId())
                .orElseGet(() -> new ProfilApprenti(apprenti));
        profil.remplacer(competences, technologies);
        profils.save(profil);

        return new ProfilResponse(profil.getCompetences(), profil.getTechnologies());
    }

    /** L'apprenti est identifié par l'e-mail de son jeton, jamais par un paramètre. */
    private Apprenti apprentiConnecte(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Le jeton ne contient pas d'e-mail");
        }
        return profils.trouverApprentiParEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucun apprenti enregistré avec cet e-mail"));
    }

    private Set<String> nettoyer(List<String> valeurs) {
        Set<String> resultat = new LinkedHashSet<>();
        if (valeurs != null) {
            for (String valeur : valeurs) {
                if (valeur != null && !valeur.isBlank()) {
                    resultat.add(valeur.trim());
                }
            }
        }
        if (resultat.size() > MAX_ELEMENTS) {
            throw new IllegalArgumentException(
                    "Maximum " + MAX_ELEMENTS + " éléments par liste");
        }
        return resultat;
    }
}