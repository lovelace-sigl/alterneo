package fr.eseo.sigl.alterneo.projets.equipe.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import fr.eseo.sigl.alterneo.projets.equipe.AjouterMembresRequest;
import fr.eseo.sigl.alterneo.projets.equipe.CreerEquipeRequest;
import fr.eseo.sigl.alterneo.projets.equipe.EquipeResponse;
import fr.eseo.sigl.alterneo.projets.equipe.service.EquipeService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projets/{projetId}/equipes")
@PreAuthorize("hasRole('CHEF_PROJET')")
public class EquipeController {

    private final EquipeService service;

    public EquipeController(EquipeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EquipeResponse> creer(@PathVariable("projetId") UUID projetId,
                                                @RequestBody CreerEquipeRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        EquipeResponse equipe = service.creer(projetId, request, jwt.getSubject());
        return ResponseEntity
                .created(URI.create("/api/projets/" + projetId + "/equipes/" + equipe.id()))
                .body(equipe);
    }

    @GetMapping
    public List<EquipeResponse> lister(@PathVariable("projetId") UUID projetId,
                                       @AuthenticationPrincipal Jwt jwt) {
        return service.lister(projetId, jwt.getSubject());
    }

    @PutMapping("/{equipeId}")
    public EquipeResponse affecter(@PathVariable("projetId") UUID projetId,
                                   @PathVariable("equipeId") UUID equipeId,
                                   @AuthenticationPrincipal Jwt jwt) {
        return service.affecter(projetId, equipeId, jwt.getSubject());
    }

    @PostMapping("/{equipeId}/membres")
    public EquipeResponse ajouterMembres(@PathVariable("projetId") UUID projetId,
                                         @PathVariable("equipeId") UUID equipeId,
                                         @RequestBody AjouterMembresRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return service.ajouterMembres(projetId, equipeId, request, jwt.getSubject());
    }

    @DeleteMapping("/{equipeId}/membres/{utilisateurId}")
    public ResponseEntity<Void> retirerMembre(@PathVariable("projetId") UUID projetId,
                                              @PathVariable("equipeId") UUID equipeId,
                                              @PathVariable("utilisateurId") String utilisateurId,
                                              @AuthenticationPrincipal Jwt jwt) {
        service.retirerMembre(projetId, equipeId, utilisateurId, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}