
package fr.eseo.sigl.alterneo.apprentis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "keycloak.server-url=http://localhost:8180",
        "keycloak.realm=alterneo",
        "keycloak.admin.client-id=test-client",
        "keycloak.admin.client-secret=test-secret",
        "keycloak.jwk-set-uri=http://localhost:8180/realms/alterneo/protocol/openid-connect/certs",
        "keycloak.issuer-uri=http://localhost:8180/realms/alterneo"
})
@AutoConfigureMockMvc
class ApprentisApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Le contexte Spring démarre")
    void contextLoads() {
        // Le test réussit si le contexte Spring démarre.
    }

    @Test
    @DisplayName("GET /api/apprentis/ping répond que le service est en ligne")
    void pingRepondEnLigne() throws Exception {

        mockMvc.perform(get("/api/apprentis/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("apprentis"))
                .andExpect(jsonPath("$.statut").value("en ligne"));
    }
}
