package fr.eseo.sigl.alterneo.apprentis.contact;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<ContactEcole, Long> {

    boolean existsByEcoleIdAndEmailIgnoreCase(Long ecoleId, String email);

    List<ContactEcole> findByEcoleIdOrderByNom(Long ecoleId);
}