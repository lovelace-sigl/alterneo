
package fr.eseo.sigl.alterneo.apprentis.utilisateur.controller;

import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.CreateUserRequest;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.dto.UserResponse;
import fr.eseo.sigl.alterneo.apprentis.utilisateur.service.KeycloakAdminService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/apprentis/admin/users")
public class UtilisateurController {

    private final KeycloakAdminService keycloakAdminService;

    public UtilisateurController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    /**
     * A01 : créer un utilisateur et lui attribuer un ou plusieurs rôles.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(
            @RequestBody CreateUserRequest request
    ) {
        UserResponse createdUser =
                keycloakAdminService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdUser);
    }

    /**
     * A02 : désactiver un compte utilisateur sans le supprimer.
     */
    @PatchMapping("/{userId}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> disableUser(
            @PathVariable String userId
    ) {
        keycloakAdminService.disableUser(userId);

        return ResponseEntity.noContent().build();
    }


    @PostMapping("/{userId}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resetUserPassword(
            @PathVariable UUID userId
    ) {
        keycloakAdminService.resetUserPassword(userId);

        return ResponseEntity.noContent().build();
    }

}
