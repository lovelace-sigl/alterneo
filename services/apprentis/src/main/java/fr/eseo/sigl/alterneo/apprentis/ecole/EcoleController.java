package fr.eseo.sigl.alterneo.apprentis.ecole;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/apprentis/ecoles")
@PreAuthorize("hasRole('RH')")
public class EcoleController {

    private final EcoleRepository repository;

    public EcoleController(EcoleRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Ecole> rechercher(@RequestParam(defaultValue = "") String nom) {
        return repository.findByNomContainingIgnoreCaseOrderByNom(nom.trim());
    }

    @PostMapping
    public ResponseEntity<Ecole> enregistrer(@RequestBody EcoleRequest request) {
        String nom = obligatoire(request.nom(), "nom");
        String ville = obligatoire(request.ville(), "ville");

        return repository.findByNomIgnoreCaseAndVilleIgnoreCase(nom, ville)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(repository.save(new Ecole(nom, ville))));
    }

    private String obligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            // Transformée en erreur 400 par le gestionnaire existant
            throw new IllegalArgumentException("Le champ " + champ + " est obligatoire");
        }
        return valeur.trim();
    }
}