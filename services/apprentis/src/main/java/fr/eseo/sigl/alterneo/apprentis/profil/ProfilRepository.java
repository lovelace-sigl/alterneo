package fr.eseo.sigl.alterneo.apprentis.profil;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.eseo.sigl.alterneo.apprentis.apprenti.Apprenti;

public interface ProfilRepository extends JpaRepository<ProfilApprenti, Long> {

    Optional<ProfilApprenti> findByApprentiId(Long apprentiId);

    @Query("select a from Apprenti a where lower(a.email) = lower(:email)")
    Optional<Apprenti> trouverApprentiParEmail(@Param("email") String email);
}