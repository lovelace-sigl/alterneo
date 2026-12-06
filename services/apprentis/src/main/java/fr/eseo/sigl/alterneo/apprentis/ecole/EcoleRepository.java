
package fr.eseo.sigl.alterneo.apprentis.ecole;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EcoleRepository extends JpaRepository<Ecole, Long> {

    Optional<Ecole> findByNomIgnoreCaseAndVilleIgnoreCase(String nom, String ville);

    List<Ecole> findByNomContainingIgnoreCaseOrderByNom(String nom);
}