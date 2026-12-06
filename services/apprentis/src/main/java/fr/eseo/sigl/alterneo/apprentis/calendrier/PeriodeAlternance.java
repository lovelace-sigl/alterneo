package fr.eseo.sigl.alterneo.apprentis.calendrier;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "periode_alternance")
public class PeriodeAlternance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypePeriode type;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    @ManyToOne(optional = false)
    private Apprenti apprenti;

    protected PeriodeAlternance() { }

    public PeriodeAlternance(CalendrierRequest r, Apprenti apprenti) {
        this.type = r.type();
        this.dateDebut = r.dateDebut();
        this.dateFin = r.dateFin();
        this.apprenti = apprenti;
    }

    public Long getId() { return id; }
    public TypePeriode getType() { return type; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public Apprenti getApprenti() { return apprenti; }
}