package fr.eseo.sigl.alterneo.projets;
import fr.eseo.sigl.alterneo.projets.projet.ProjetRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import fr.eseo.sigl.alterneo.projets.projet.Projet;
import fr.eseo.sigl.alterneo.projets.projet.ProjetResponse;
import fr.eseo.sigl.alterneo.projets.projet.repository.ProjetRepository;
import fr.eseo.sigl.alterneo.projets.projet.service.ProjetService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjetServiceTest {

    private static final LocalDate DEBUT = LocalDate.of(2027, 1, 4);
    private static final LocalDate FIN = LocalDate.of(2027, 6, 30);

    @Mock
    private ProjetRepository repository;

    @InjectMocks
    private ProjetService service;

    @Test
    void creer_shouldSaveTrimmedProjectWithCpId() {
        when(repository.save(any(Projet.class))).thenAnswer(i -> i.getArgument(0));

        ProjetResponse response = service.creer(
                new ProjetRequest("  Projet  ", "  Description  ", "  ESEO  ", DEBUT, FIN), "cp-1");

        ArgumentCaptor<Projet> captor = ArgumentCaptor.forClass(Projet.class);
        verify(repository).save(captor.capture());
        Projet projet = captor.getValue();

        assertEquals("Projet", projet.getNom());
        assertEquals("Description", projet.getDescription());
        assertEquals("ESEO", projet.getClient());
        assertEquals(DEBUT, projet.getDateDebut());
        assertEquals(FIN, projet.getDateFin());
        assertEquals("cp-1", projet.getCpId());
        assertEquals("cp-1", response.cpId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void creer_shouldStoreNullDescription_whenDescriptionIsMissing(String description) {
        when(repository.save(any(Projet.class))).thenAnswer(i -> i.getArgument(0));

        ProjetResponse response = service.creer(
                new ProjetRequest("Projet", description, "ESEO", DEBUT, FIN), "cp-1");

        assertNull(response.description());
    }

    @Test
    void creer_shouldNotSave_whenRequestIsInvalid() {
        ProjetRequest request = new ProjetRequest("Projet", null, "ESEO", FIN, DEBUT);

        assertThrows(IllegalArgumentException.class, () -> service.creer(request, "cp-1"));

        verifyNoInteractions(repository);
    }
}