package fr.eseo.sigl.alterneo.projets.equipe;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.projet.Projet;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipe")
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String nom;

    /** Chef de projet responsable de l'équipe, membre d'office. */
    @Column(name = "cp_id", nullable = false, updatable = false)
    private String cpId;

    /** Identifiants Keycloak des collaborateurs. */
    @ElementCollection
    @CollectionTable(name = "equipe_membre", joinColumns = @JoinColumn(name = "equipe_id"))
    @Column(name = "utilisateur_id", nullable = false)
    private Set<String> membres = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "projet_equipe",
            joinColumns = @JoinColumn(name = "equipe_id"),
            inverseJoinColumns = @JoinColumn(name = "projet_id"))
    private Set<Projet> projets = new HashSet<>();

    protected Equipe() {
        // Requis par JPA
    }

    public Equipe(String nom, String cpId) {
        this.nom = nom;
        this.cpId = cpId;
    }

    public void affecterA(Projet projet) {
        projets.add(projet);
    }

    public boolean ajouterMembre(String utilisateurId) {
        return membres.add(utilisateurId);
    }

    public boolean retirerMembre(String utilisateurId) {
        return membres.remove(utilisateurId);
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getCpId() {
        return cpId;
    }

    public Set<String> getMembres() {
        return Set.copyOf(membres);
    }

    public Set<Projet> getProjets() {
        return Set.copyOf(projets);
    }
}