package fr.eseo.sigl.alterneo.apprentis.utilisateur.dto;
import java.util.Set;

public record UserResponse(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        Set<String> roles,
        boolean enabled
) {
}