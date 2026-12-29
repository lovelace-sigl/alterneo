package fr.eseo.sigl.alterneo.apprentis.contact;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import jakarta.persistence.*;

@Entity
@Table(name = "contact_ecole")
public class ContactEcole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    @Enumerated(EnumType.STRING)
    private TypeContact type;

    @ManyToOne(optional = false)
    private Ecole ecole;

    protected ContactEcole() { }

    public ContactEcole(ContactRequest r, Ecole ecole) {
        this.nom = r.nom().trim();
        this.prenom = r.prenom().trim();
        this.email = r.email().trim().toLowerCase();
        this.telephone = (r.telephone() == null || r.telephone().isBlank())
                ? null : r.telephone().trim();
        this.type = r.type();
        this.ecole = ecole;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public TypeContact getType() { return type; }
    public Ecole getEcole() { return ecole; }
        public void mettreAJourCoordonnees(String email, String telephone) {
        this.email = email.trim().toLowerCase();
        this.telephone = (telephone == null || telephone.isBlank()) ? null : telephone.trim();
    }
}