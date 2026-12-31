package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.projet.ChangerVisibiliteRequest;
import fr.eseo.sigl.alterneo.projets.projet.Projet;
import fr.eseo.sigl.alterneo.projets.projet.Visibilite;
import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetIntrouvableException;
import fr.eseo.sigl.alterneo.projets.projet.repository.ProjetRepository;
import fr.eseo.sigl.alterneo.projets.projet.service.ProjetService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class VisibiliteTest {

    @Mock
    private ProjetRepository repository;

    @InjectMocks
    private ProjetService service;

    private final UUID id = UUID.randomUUID();
    private final ChangerVisibiliteRequest confidentiel =
            new ChangerVisibiliteRequest("CONFIDENTIEL");

    private Projet projetDe(String cpId) {
        return new Projet("Projet", null, "ESEO",
                LocalDate.of(2027, 1, 4), LocalDate.of(2027, 6, 30), cpId);
    }

    @Test
    void changerVisibilite_shouldSave_whenResponsable() {
        Projet projet = projetDe("cp-1");
        when(repository.findById(id)).thenReturn(Optional.of(projet));
        when(repository.save(projet)).thenReturn(projet);

        assertEquals(Visibilite.CONFIDENTIEL,
                service.changerVisibilite(id, confidentiel, "cp-1").visibilite());
    }

    @Test
    void changerVisibilite_shouldRefuse_whenOtherCp() {
        Projet projet = projetDe("cp-1");
        when(repository.findById(id)).thenReturn(Optional.of(projet));

        assertThrows(AccessDeniedException.class,
                () -> service.changerVisibilite(id, confidentiel, "cp-2"));
        assertEquals(Visibilite.RESTREINT, projet.getVisibilite());
        verify(repository, never()).save(any());
    }

    @Test
    void changerVisibilite_shouldThrow_whenProjectUnknown() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProjetIntrouvableException.class,
                () -> service.changerVisibilite(id, confidentiel, "cp-1"));
    }

    @Test
    void changerVisibilite_shouldThrow_whenValueUnknown() {
        ChangerVisibiliteRequest request = new ChangerVisibiliteRequest("SECRET");

        assertThrows(IllegalArgumentException.class,
                () -> service.changerVisibilite(id, request, "cp-1"));
    }
}