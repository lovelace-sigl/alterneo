package fr.eseo.sigl.alterneo.apprentis.moi;

import java.util.Optional;

import org.springframework.data.repository.Repository;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;

public interface ApprentiConnecteRepository extends Repository<Apprenti, Long> {

    Optional<Apprenti> findByEmailIgnoreCase(String email);
}