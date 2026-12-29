package fr.eseo.sigl.alterneo.apprentis.apprenti;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprentiRepository extends JpaRepository<Apprenti, Long> {

    boolean existsByEmailIgnoreCase(String email);
}