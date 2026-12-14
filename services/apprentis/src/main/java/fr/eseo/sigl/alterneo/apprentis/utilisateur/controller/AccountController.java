package fr.eseo.sigl.alterneo.apprentis.utilisateur.controller;

import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.ForgotPasswordRequest;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.service.KeycloakAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class AccountController {

    private final KeycloakAdminService keycloakAdminService;

    public AccountController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(
            @RequestBody ForgotPasswordRequest request) {

        keycloakAdminService.requestPasswordReset(request.email());

        return ResponseEntity.accepted().build();
    }
}