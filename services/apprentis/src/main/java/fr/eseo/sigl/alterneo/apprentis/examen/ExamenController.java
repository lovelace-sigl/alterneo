package fr.eseo.sigl.alterneo.apprentis.examen;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import fr.eseo.sigl.alterneo.apprentis.apprenti.ApprentiRepository;

@RestController
@RequestMapping("/api/apprentis/{apprentiId}/examens")
@PreAuthorize("hasRole('RH')")
public class ExamenController {

    private final ExamenRepository examens;
    private final ApprentiRepository apprentis;

    public ExamenController(ExamenRepository examens, ApprentiRepository apprentis) {
        this.examens = examens;
        this.apprentis = apprentis;
    }

    @GetMapping
    public List<PeriodeExamen> lister(@PathVariable Long apprentiId) {
        return examens.findByApprentiIdOrderByDateDebut(apprentiId);
    }

    @PostMapping
    public ResponseEntity<PeriodeExamen> creer(
            @PathVariable Long apprentiId, @RequestBody ExamenRequest r) {

        verifier(r);
        Apprenti apprenti = apprentis.findById(apprentiId)
                .orElseThrow(() -> new IllegalArgumentException("Apprenti inconnu"));

        if (examens.existeChevauchement(apprentiId, 0L, r.dateDebut(), r.dateFin())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(examens.save(new PeriodeExamen(r, apprenti)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PeriodeExamen> modifier(
            @PathVariable Long apprentiId, @PathVariable Long id,
            @RequestBody ExamenRequest r) {

        verifier(r);
        PeriodeExamen periode = examens.findById(id)
                .filter(p -> p.getApprenti().getId().equals(apprentiId))
                .orElseThrow(() -> new IllegalArgumentException("Période inconnue"));

        if (examens.existeChevauchement(apprentiId, id, r.dateDebut(), r.dateFin())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        periode.modifier(r);
        return ResponseEntity.ok(examens.save(periode));
    }

    private void verifier(ExamenRequest r) {
        if (r.libelle() == null || r.libelle().isBlank()
                || r.dateDebut() == null || r.dateFin() == null) {
            throw new IllegalArgumentException(
                    "Le libellé et les deux dates sont obligatoires");
        }
        if (r.dateFin().isBefore(r.dateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas précéder la date de début");
        }
    }
}