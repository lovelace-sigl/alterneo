package fr.eseo.sigl.alterneo.apprentis.maitre;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MaitreRepository extends JpaRepository<MaitreApprentissage, Long> {

    Optional<MaitreApprentissage> findByEmailIgnoreCase(String email);
}