package fr.eseo.sigl.alterneo.apprentis.maitre;

import jakarta.persistence.*;

@Entity
@Table(name = "maitre_apprentissage")
public class MaitreApprentissage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;

    @Column(unique = true)
    private String email;

    private String telephone;
    private String fonction;

    protected MaitreApprentissage() { }

    public MaitreApprentissage(MaitreRequest r) {
        this.nom = r.nom().trim();
        this.prenom = r.prenom().trim();
        this.email = r.email().trim().toLowerCase();
        this.telephone = (r.telephone() == null || r.telephone().isBlank())
                ? null : r.telephone().trim();
        this.fonction = r.fonction().trim();
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public String getFonction() { return fonction; }
}