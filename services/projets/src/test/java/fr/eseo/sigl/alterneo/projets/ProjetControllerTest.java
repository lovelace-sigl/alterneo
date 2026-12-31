package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.projet.Projet;
import fr.eseo.sigl.alterneo.projets.projet.ProjetRequest;
import fr.eseo.sigl.alterneo.projets.projet.ProjetResponse;
import fr.eseo.sigl.alterneo.projets.projet.Visibilite;
import fr.eseo.sigl.alterneo.projets.projet.controller.ProjetController;
import fr.eseo.sigl.alterneo.projets.projet.service.ProjetService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class ProjetControllerTest {

    @Mock
    private ProjetService service;

    @InjectMocks
    private ProjetController controller;

    @Test
    void creer_shouldReturn201WithLocation_andUseJwtSubjectAsCpId() {
        LocalDate debut = LocalDate.of(2027, 1, 4);
        LocalDate fin = LocalDate.of(2027, 6, 30);
        UUID id = UUID.randomUUID();

        ProjetRequest request = new ProjetRequest("Projet", null, "ESEO", debut, fin);
        ProjetResponse attendu = new ProjetResponse(
                id, "Projet", null, "ESEO", debut, fin, "cp-1", Visibilite.RESTREINT);

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("cp-1")
                .build();

        when(service.creer(request, "cp-1")).thenReturn(attendu);

        ResponseEntity<ProjetResponse> response = controller.creer(request, jwt);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(URI.create("/api/projets/" + id), response.getHeaders().getLocation());
        assertEquals(attendu, response.getBody());
        verify(service).creer(request, "cp-1");
    }

    @Test
    void nouveauProjet_shouldBeRestreint_whenCreated() {
        Projet projet = new Projet("Projet", null, "ESEO",
                LocalDate.of(2027, 1, 4), LocalDate.of(2027, 6, 30), "cp-1");

        assertEquals(Visibilite.RESTREINT, projet.getVisibilite());
    }
}