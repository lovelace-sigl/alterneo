package fr.eseo.sigl.alterneo.apprentis.apprenti;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;

@RestController
@RequestMapping("/api/apprentis")
@PreAuthorize("hasRole('RH')")
public class ApprentiController {

    private final ApprentiRepository apprentis;
    private final EcoleRepository ecoles;

    public ApprentiController(ApprentiRepository apprentis, EcoleRepository ecoles) {
        this.apprentis = apprentis;
        this.ecoles = ecoles;
    }

    @PostMapping
    public ResponseEntity<Apprenti> enregistrer(@RequestBody ApprentiRequest r) {
        verifier(r);
        Ecole ecole = ecoles.findById(r.ecoleId())
                .orElseThrow(() -> new IllegalArgumentException("École inconnue"));

        if (apprentis.existsByEmailIgnoreCase(r.email().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(apprentis.save(new Apprenti(r, ecole)));
    }

    private void verifier(ApprentiRequest r) {
        if (vide(r.nom()) || vide(r.prenom()) || vide(r.email())
                || vide(r.serviceAccueil()) || r.dateNaissance() == null
                || r.typeContrat() == null || r.dateDebut() == null
                || r.dateFin() == null || r.ecoleId() == null) {
            throw new IllegalArgumentException("Tous les champs sont obligatoires");
        }
        if (!r.dateFin().isAfter(r.dateDebut())) {
            throw new IllegalArgumentException("La date de fin doit suivre la date de début");
        }
    }

    private boolean vide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}