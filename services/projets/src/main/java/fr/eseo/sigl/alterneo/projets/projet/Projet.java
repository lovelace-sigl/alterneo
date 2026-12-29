package fr.eseo.sigl.alterneo.projets.projet;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "projet")
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 150)
    private String client;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    /** Identifiant Keycloak (claim "sub") du chef de projet responsable. */
    @Column(name = "cp_id", nullable = false, updatable = false)
    private String cpId;

    protected Projet() {
        // Requis par JPA
    }

    public Projet(String nom, String description, String client,
                  LocalDate dateDebut, LocalDate dateFin, String cpId) {
        this.nom = nom;
        this.description = description;
        this.client = client;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.cpId = cpId;
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public String getClient() {
        return client;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public String getCpId() {
        return cpId;
    }

    public static class ProjetRequest {
    }
}