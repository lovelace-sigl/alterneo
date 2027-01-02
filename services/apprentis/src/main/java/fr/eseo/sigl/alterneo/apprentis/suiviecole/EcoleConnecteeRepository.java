package fr.eseo.sigl.alterneo.apprentis.suiviecole;

import java.util.List;

import org.springframework.data.repository.Repository;

import fr.eseo.sigl.alterneo.apprentis.contact.ContactEcole;

public interface EcoleConnecteeRepository extends Repository<ContactEcole, Long> {

    List<ContactEcole> findByEmailIgnoreCase(String email);
}