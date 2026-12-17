package fr.eseo.sigl.alterneo.apprentis.maitre;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import fr.eseo.sigl.alterneo.apprentis.apprenti.ApprentiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/apprentis/{apprentiId}/maitre")
@PreAuthorize("hasRole('RH')")
public class MaitreController {

    private final MaitreRepository maitres;
    private final ApprentiRepository apprentis;

    public MaitreController(MaitreRepository maitres, ApprentiRepository apprentis) {
        this.maitres = maitres;
        this.apprentis = apprentis;
    }

    @PutMapping
    public ResponseEntity<MaitreApprentissage> affecter(
            @PathVariable Long apprentiId, @RequestBody MaitreRequest r) {

        verifier(r);
        Apprenti apprenti = apprentis.findById(apprentiId)
                .orElseThrow(() -> new IllegalArgumentException("Apprenti inconnu"));

        var existant = maitres.findByEmailIgnoreCase(r.email().trim());
        MaitreApprentissage maitre = existant
                .orElseGet(() -> maitres.save(new MaitreApprentissage(r)));

        apprenti.setMaitre(maitre);
        apprentis.save(apprenti);

        return ResponseEntity
                .status(existant.isPresent() ? HttpStatus.OK : HttpStatus.CREATED)
                .body(maitre);
    }

    private void verifier(MaitreRequest r) {
        if (vide(r.nom()) || vide(r.prenom()) || vide(r.email()) || vide(r.fonction())) {
            throw new IllegalArgumentException(
                    "Le nom, le prénom, l'e-mail et la fonction sont obligatoires");
        }
        if (!r.email().contains("@")) {
            throw new IllegalArgumentException("L'e-mail n'est pas valide");
        }
    }

    private boolean vide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}