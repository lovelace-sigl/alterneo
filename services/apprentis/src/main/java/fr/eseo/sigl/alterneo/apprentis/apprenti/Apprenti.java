package fr.eseo.sigl.alterneo.apprentis.apprenti;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "apprenti")
public class Apprenti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;

    @Column(unique = true)
    private String email;

    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    private TypeContrat typeContrat;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String serviceAccueil;

    @ManyToOne(optional = false)
    private Ecole ecole;

    protected Apprenti() { }

    public Apprenti(ApprentiRequest r, Ecole ecole) {
        this.nom = r.nom().trim();
        this.prenom = r.prenom().trim();
        this.email = r.email().trim().toLowerCase();
        this.dateNaissance = r.dateNaissance();
        this.typeContrat = r.typeContrat();
        this.dateDebut = r.dateDebut();
        this.dateFin = r.dateFin();
        this.serviceAccueil = r.serviceAccueil().trim();
        this.ecole = ecole;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public TypeContrat getTypeContrat() { return typeContrat; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public String getServiceAccueil() { return serviceAccueil; }
    public Ecole getEcole() { return ecole; }
}