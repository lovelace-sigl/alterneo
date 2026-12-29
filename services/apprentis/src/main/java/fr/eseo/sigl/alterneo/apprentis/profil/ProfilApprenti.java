package fr.eseo.sigl.alterneo.apprentis.profil;

import java.util.LinkedHashSet;
import java.util.Set;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "profil_apprenti")
public class ProfilApprenti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    private Apprenti apprenti;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> competences = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> technologies = new LinkedHashSet<>();

    protected ProfilApprenti() { }

    public ProfilApprenti(Apprenti apprenti) {
        this.apprenti = apprenti;
    }

    public void remplacer(Set<String> competences, Set<String> technologies) {
        this.competences.clear();
        this.competences.addAll(competences);
        this.technologies.clear();
        this.technologies.addAll(technologies);
    }

    public Long getId() { return id; }
    public Apprenti getApprenti() { return apprenti; }
    public Set<String> getCompetences() { return competences; }
    public Set<String> getTechnologies() { return technologies; }
}