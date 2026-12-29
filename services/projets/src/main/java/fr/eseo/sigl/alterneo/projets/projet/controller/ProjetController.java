package fr.eseo.sigl.alterneo.projets.projet.controller;

import java.net.URI;

import fr.eseo.sigl.alterneo.projets.projet.ProjetRequest;
import fr.eseo.sigl.alterneo.projets.projet.ProjetResponse;
import fr.eseo.sigl.alterneo.projets.projet.service.ProjetService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projets")
public class ProjetController {

    private final ProjetService service;

    public ProjetController(ProjetService service) {
        this.service = service;
    }

    /** C01 : un chef de projet crée un projet dont il devient responsable. */
    @PostMapping
    @PreAuthorize("hasRole('CHEF_PROJET')")
    public ResponseEntity<ProjetResponse> creer(
            @RequestBody ProjetRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        ProjetResponse projet = service.creer(request, jwt.getSubject());

        return ResponseEntity
                .created(URI.create("/api/projets/" + projet.id()))
                .body(projet);
    }
}