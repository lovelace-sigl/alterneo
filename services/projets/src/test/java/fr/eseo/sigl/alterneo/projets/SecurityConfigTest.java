package fr.eseo.sigl.alterneo.projets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import fr.eseo.sigl.alterneo.projets.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

class SecurityConfigTest {

    private final SecurityConfig config = new SecurityConfig();

    private Jwt.Builder jwt() {
        return Jwt.withTokenValue("token").header("alg", "none").subject("user-1");
    }

    private List<String> autorites(Jwt jwt) {
        return config.jwtAuthenticationConverter().convert(jwt)
                .getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }

    @Test
    void converter_shouldMapRealmRoles() {
        Jwt token = jwt()
                .claim("realm_access", Map.of("roles", List.of("CHEF_PROJET", "RH")))
                .build();

        assertEquals(List.of("ROLE_CHEF_PROJET", "ROLE_RH"), autorites(token));
    }

    @Test
    void converter_shouldReturnNoRole_whenRealmAccessIsMissing() {
        assertTrue(autorites(jwt().build()).isEmpty());
    }

    @Test
    void converter_shouldReturnNoRole_whenRolesIsNotACollection() {
        Jwt token = jwt().claim("realm_access", Map.of("roles", "invalide")).build();

        assertTrue(autorites(token).isEmpty());
    }

    @Test
    void jwtDecoder_shouldBeCreated() {
        ReflectionTestUtils.setField(config, "jwkSetUri", "http://localhost/certs");
        ReflectionTestUtils.setField(config, "issuerUri", "http://localhost/realms/test");

        assertNotNull(config.jwtDecoder());
    }
}