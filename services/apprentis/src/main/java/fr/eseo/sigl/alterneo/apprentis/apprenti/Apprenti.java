package fr.eseo.sigl.alterneo.apprentis.apprenti;

import java.time.LocalDate;

import fr.eseo.sigl.alterneo.apprentis.ecole.Ecole;
import fr.eseo.sigl.alterneo.apprentis.maitre.MaitreApprentissage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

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

        @ManyToOne
    private MaitreApprentissage maitre;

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
        public MaitreApprentissage getMaitre() { return maitre; }
    public void setMaitre(MaitreApprentissage maitre) { this.maitre = maitre; }
}