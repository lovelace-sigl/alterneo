package fr.eseo.sigl.alterneo.apprentis.contact;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.ecole.EcoleRepository;

@RestController
@RequestMapping("/api/apprentis/ecoles/{ecoleId}/contacts")
@PreAuthorize("hasRole('RH')")
public class ContactController {

    private final ContactRepository contacts;
    private final EcoleRepository ecoles;

    public ContactController(ContactRepository contacts, EcoleRepository ecoles) {
        this.contacts = contacts;
        this.ecoles = ecoles;
    }

    @GetMapping
    public List<ContactEcole> lister(@PathVariable Long ecoleId) {
        return contacts.findByEcoleIdOrderByNom(ecoleId);
    }

    @PostMapping
    public ResponseEntity<ContactEcole> enregistrer(
            @PathVariable Long ecoleId, @RequestBody ContactRequest r) {

        verifier(r);
        Ecole ecole = ecoles.findById(ecoleId)
                .orElseThrow(() -> new IllegalArgumentException("École inconnue"));

        if (contacts.existsByEcoleIdAndEmailIgnoreCase(ecoleId, r.email().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contacts.save(new ContactEcole(r, ecole)));
    }

    private void verifier(ContactRequest r) {
        if (vide(r.nom()) || vide(r.prenom()) || vide(r.email()) || r.type() == null) {
            throw new IllegalArgumentException(
                    "Le nom, le prénom, l'e-mail et le type sont obligatoires");
        }
        if (!r.email().contains("@")) {
            throw new IllegalArgumentException("L'e-mail n'est pas valide");
        }
    }

    private boolean vide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}