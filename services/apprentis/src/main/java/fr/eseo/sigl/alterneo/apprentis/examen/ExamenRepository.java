package fr.eseo.sigl.alterneo.apprentis.examen;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExamenRepository extends JpaRepository<PeriodeExamen, Long> {

    List<PeriodeExamen> findByApprentiIdOrderByDateDebut(Long apprentiId);

    @Query("""
            select count(p) > 0 from PeriodeExamen p
            where p.apprenti.id = :apprentiId
              and p.id <> :exclureId
              and p.dateDebut <= :fin
              and p.dateFin >= :debut
            """)
    boolean existeChevauchement(@Param("apprentiId") Long apprentiId,
                                @Param("exclureId") Long exclureId,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin);
}