package fr.eseo.sigl.alterneo.apprentis.calendrier;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import fr.eseo.sigl.alterneo.apprentis.apprenti.ApprentiRepository;

@RestController
@RequestMapping("/api/apprentis/{apprentiId}/calendrier")
@PreAuthorize("hasRole('RH')")
public class CalendrierController {

    private final CalendrierRepository calendrier;
    private final ApprentiRepository apprentis;

    public CalendrierController(CalendrierRepository calendrier, ApprentiRepository apprentis) {
        this.calendrier = calendrier;
        this.apprentis = apprentis;
    }

    @GetMapping
    public List<PeriodeAlternance> lister(@PathVariable Long apprentiId) {
        return calendrier.findByApprentiIdOrderByDateDebut(apprentiId);
    }

    @PostMapping
    public ResponseEntity<PeriodeAlternance> ajouter(
            @PathVariable Long apprentiId, @RequestBody CalendrierRequest r) {

        Apprenti apprenti = trouverApprenti(apprentiId);
        verifier(r);
        if (chevauche(apprentiId, r)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(calendrier.save(new PeriodeAlternance(r, apprenti)));
    }

    @PostMapping(path = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<PeriodeAlternance>> importer(
            @PathVariable Long apprentiId, @RequestParam("fichier") MultipartFile fichier)
            throws IOException {

        Apprenti apprenti = trouverApprenti(apprentiId);
        List<CalendrierRequest> lignes = CalendrierCsvParser.lire(
                new String(fichier.getBytes(), StandardCharsets.UTF_8));
        if (lignes.isEmpty()) {
            throw new IllegalArgumentException("Le fichier ne contient aucune période");
        }

        // Tout est vérifié AVANT d'enregistrer quoi que ce soit.
        for (int i = 0; i < lignes.size(); i++) {
            CalendrierRequest r = lignes.get(i);
            verifier(r);
            if (chevauche(apprentiId, r) || chevaucheAvant(lignes, i)) {
                throw new IllegalArgumentException(
                        "Période " + (i + 1) + " : chevauchement avec une autre période");
            }
        }

        List<PeriodeAlternance> creees = new ArrayList<>();
        for (CalendrierRequest r : lignes) {
            creees.add(calendrier.save(new PeriodeAlternance(r, apprenti)));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(creees);
    }

    private Apprenti trouverApprenti(Long id) {
        return apprentis.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Apprenti inconnu"));
    }

    private boolean chevauche(Long apprentiId, CalendrierRequest r) {
        return calendrier.existsByApprentiIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                apprentiId, r.dateFin(), r.dateDebut());
    }

    private boolean chevaucheAvant(List<CalendrierRequest> lignes, int index) {
        CalendrierRequest r = lignes.get(index);
        for (int j = 0; j < index; j++) {
            CalendrierRequest autre = lignes.get(j);
            if (!autre.dateDebut().isAfter(r.dateFin()) && !autre.dateFin().isBefore(r.dateDebut())) {
                return true;
            }
        }
        return false;
    }

    private void verifier(CalendrierRequest r) {
        if (r.type() == null || r.dateDebut() == null || r.dateFin() == null) {
            throw new IllegalArgumentException("Le type et les deux dates sont obligatoires");
        }
        if (r.dateFin().isBefore(r.dateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas précéder la date de début");
        }
    }
}