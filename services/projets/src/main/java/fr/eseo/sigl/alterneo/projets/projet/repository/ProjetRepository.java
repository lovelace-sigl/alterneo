package fr.eseo.sigl.alterneo.projets.projet.repository;

import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.projet.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjetRepository extends JpaRepository<Projet, UUID> {
}