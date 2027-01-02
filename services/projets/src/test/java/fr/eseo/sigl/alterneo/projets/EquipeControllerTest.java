package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.equipe.AjouterMembresRequest;
import fr.eseo.sigl.alterneo.projets.equipe.CreerEquipeRequest;
import fr.eseo.sigl.alterneo.projets.equipe.EquipeResponse;
import fr.eseo.sigl.alterneo.projets.equipe.controller.EquipeController;
import fr.eseo.sigl.alterneo.projets.equipe.exception.AnnuaireIndisponibleException;
import fr.eseo.sigl.alterneo.projets.equipe.exception.ConflitException;
import fr.eseo.sigl.alterneo.projets.equipe.exception.EquipeExceptionHandler;
import fr.eseo.sigl.alterneo.projets.equipe.exception.EquipeIntrouvableException;
import fr.eseo.sigl.alterneo.projets.equipe.service.EquipeService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock
    private EquipeService service;
    @InjectMocks
    private EquipeController controller;

    private final UUID projetId = UUID.randomUUID();
    private final UUID equipeId = UUID.randomUUID();
    private final Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "none").subject("cp-1").build();
    private final EquipeResponse equipe =
            new EquipeResponse(equipeId, "Back", "cp-1", Set.of("cp-1"));

    @Test
    void creer_shouldReturn201_whenValid() {
        var request = new CreerEquipeRequest("Back");
        when(service.creer(projetId, request, "cp-1")).thenReturn(equipe);

        var reponse = controller.creer(projetId, request, jwt);

        assertEquals(HttpStatus.CREATED, reponse.getStatusCode());
        assertEquals(equipe, reponse.getBody());
    }

    @Test
    void endpoints_shouldDelegateWithJwtSubject_whenCalled() {
        var ajout = new AjouterMembresRequest(Set.of("x"));
        when(service.lister(projetId, "cp-1")).thenReturn(List.of(equipe));
        when(service.affecter(projetId, equipeId, "cp-1")).thenReturn(equipe);
        when(service.ajouterMembres(projetId, equipeId, ajout, "cp-1")).thenReturn(equipe);

        assertEquals(List.of(equipe), controller.lister(projetId, jwt));
        assertEquals(equipe, controller.affecter(projetId, equipeId, jwt));
        assertEquals(equipe, controller.ajouterMembres(projetId, equipeId, ajout, jwt));
        assertEquals(HttpStatus.NO_CONTENT,
                controller.retirerMembre(projetId, equipeId, "x", jwt).getStatusCode());
        verify(service).retirerMembre(projetId, equipeId, "x", "cp-1");
    }

    @Test
    void handler_shouldMapStatuses_whenExceptions() {
        var handler = new EquipeExceptionHandler();

        assertEquals(400, handler.requeteInvalide(new IllegalArgumentException("x")).getStatus());
        assertEquals(400, handler.requeteInvalide(new RuntimeException()).getStatus());
        assertEquals(404, handler.introuvable(new EquipeIntrouvableException("x")).getStatus());
        assertEquals(409, handler.conflit(new ConflitException("x")).getStatus());
        assertEquals(502,
                handler.annuaireIndisponible(new AnnuaireIndisponibleException(null)).getStatus());
    }

    @Test
    void valider_shouldThrow_whenInvalid() {
        var sansNom = new CreerEquipeRequest(" ");
        var vide = new AjouterMembresRequest(Set.of());
        var malForme = new AjouterMembresRequest(Set.of("abc"));

        assertThrows(IllegalArgumentException.class, sansNom::valider);
        assertThrows(IllegalArgumentException.class, vide::valider);
        assertThrows(IllegalArgumentException.class, malForme::valider);
    }
}