package fr.eseo.sigl.alterneo.apprentis.utilisateur.dto;

import java.util.Set;

public record CreateUserRequest(
        String username,
        String email,
        String firstName,
        String lastName,
        Set<String> roles
) {
}
