package fr.eseo.sigl.alterneo.apprentis.suiviecole;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.Repository;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;

public interface ApprentisEcoleRepository extends Repository<Apprenti, Long> {

    List<Apprenti> findByEcoleIdOrderByNom(Long ecoleId);

    Optional<Apprenti> findByIdAndEcoleId(Long id, Long ecoleId);
}