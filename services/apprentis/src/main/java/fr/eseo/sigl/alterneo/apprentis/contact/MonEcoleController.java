package fr.eseo.sigl.alterneo.apprentis.contact;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/apprentis/mon-ecole/contacts")
@PreAuthorize("hasRole('ECOLE')")
public class MonEcoleController {

    private final ContactRepository contacts;

    public MonEcoleController(ContactRepository contacts) {
        this.contacts = contacts;
    }

    @GetMapping
    public List<ContactEcole> lister(@AuthenticationPrincipal Jwt jwt) {
        Long ecoleId = monContact(jwt).getEcole().getId();
        return contacts.findByEcoleIdOrderByNom(ecoleId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactEcole> mettreAJour(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @RequestBody CoordonneesRequest r) {

        ContactEcole moi = monContact(jwt);
        Long ecoleId = moi.getEcole().getId();
        verifier(r);
        String email = r.email().trim().toLowerCase();

        ContactEcole cible = contacts.findById(id)
                .filter(c -> c.getEcole().getId().equals(ecoleId))
                .orElseThrow(() -> new IllegalArgumentException("Contact inconnu"));

        // L'e-mail identifie l'utilisateur : le changer ici le couperait de son accès.
        if (cible.getId().equals(moi.getId()) && !cible.getEmail().equalsIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "Vous ne pouvez pas modifier votre propre e-mail ici");
        }
        if (contacts.existsByEcoleIdAndEmailIgnoreCaseAndIdNot(ecoleId, email, id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        cible.mettreAJourCoordonnees(email, r.telephone());
        return ResponseEntity.ok(contacts.save(cible));
    }

    /** L'école de l'utilisateur est celle dont il est un contact enregistré (R03). */
    private ContactEcole monContact(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Le jeton ne contient pas d'e-mail");
        }
        List<ContactEcole> trouves = contacts.findByEmailIgnoreCase(email.trim());
        if (trouves.isEmpty()) {
            throw new IllegalArgumentException("Aucun contact d'école avec cet e-mail");
        }
        if (trouves.size() > 1) {
            throw new IllegalArgumentException("Cet e-mail est rattaché à plusieurs écoles");
        }
        return trouves.get(0);
    }

    private void verifier(CoordonneesRequest r) {
        if (r.email() == null || r.email().isBlank() || !r.email().contains("@")) {
            throw new IllegalArgumentException("L'e-mail est obligatoire et doit être valide");
        }
    }
}