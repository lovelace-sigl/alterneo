package fr.eseo.sigl.alterneo.apprentis.calendrier;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CalendrierRepository extends JpaRepository<PeriodeAlternance, Long> {

    List<PeriodeAlternance> findByApprentiIdOrderByDateDebut(Long apprentiId);

    // Chevauchement : début existant <= fin demandée ET fin existante >= début demandé
    boolean existsByApprentiIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long apprentiId, LocalDate fin, LocalDate debut);
}