package fr.eseo.sigl.alterneo.apprentis.apprenti;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprentiRepository extends JpaRepository<Apprenti, Long> {

    boolean existsByEmailIgnoreCase(String email);

    List<Apprenti> findByMaitreIdOrderByNom(Long maitreId);

    Optional<Apprenti> findByIdAndMaitreId(Long id, Long maitreId);
}