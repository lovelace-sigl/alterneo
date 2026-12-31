package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.projet.ChangerVisibiliteRequest;
import fr.eseo.sigl.alterneo.projets.projet.ProjetResponse;
import fr.eseo.sigl.alterneo.projets.projet.Visibilite;
import fr.eseo.sigl.alterneo.projets.projet.controller.ProjetController;
import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetExceptionHandler;
import fr.eseo.sigl.alterneo.projets.projet.exception.ProjetIntrouvableException;
import fr.eseo.sigl.alterneo.projets.projet.service.ProjetService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ProblemDetail;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class VisibiliteControllerTest {

    @Mock
    private ProjetService service;

    @InjectMocks
    private ProjetController controller;

    @Test
    void changerVisibilite_shouldUseJwtSubject_whenCalled() {
        UUID id = UUID.randomUUID();
        ChangerVisibiliteRequest request = new ChangerVisibiliteRequest("CONFIDENTIEL");
        ProjetResponse attendu = new ProjetResponse(id, "Projet", null, "ESEO",
                LocalDate.of(2027, 1, 4), LocalDate.of(2027, 6, 30),
                "cp-1", Visibilite.CONFIDENTIEL);
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("cp-1")
                .build();
        when(service.changerVisibilite(id, request, "cp-1")).thenReturn(attendu);

        assertEquals(attendu, controller.changerVisibilite(id, request, jwt));
    }

    @Test
    void projetIntrouvable_shouldReturn404_whenHandled() {
        ProblemDetail detail = new ProjetExceptionHandler()
                .projetIntrouvable(new ProjetIntrouvableException());

        assertEquals(404, detail.getStatus());
    }
}