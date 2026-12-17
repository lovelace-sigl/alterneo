package fr.eseo.sigl.alterneo.apprentis.examen;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "periode_examen")
public class PeriodeExamen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelle;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    @ManyToOne(optional = false)
    private Apprenti apprenti;

    protected PeriodeExamen() { }

    public PeriodeExamen(ExamenRequest r, Apprenti apprenti) {
        this.apprenti = apprenti;
        modifier(r);
    }

    public void modifier(ExamenRequest r) {
        this.libelle = r.libelle().trim();
        this.dateDebut = r.dateDebut();
        this.dateFin = r.dateFin();
    }

    public Long getId() { return id; }
    public String getLibelle() { return libelle; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public Apprenti getApprenti() { return apprenti; }
}