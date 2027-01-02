package fr.eseo.sigl.alterneo.projets.equipe.repository;

import java.util.List;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.equipe.Equipe;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipeRepository extends JpaRepository<Equipe, UUID> {

    List<Equipe> findByProjets_Id(UUID projetId);

    boolean existsByNomIgnoreCaseAndCpId(String nom, String cpId);
}