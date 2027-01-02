package com.luisbaquiax.adminelectoralservice;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Arranque del contexto y reglas de acceso al servicio. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=" + AdminElectoralServiceApplicationTests.SECRETO
})
@AutoConfigureMockMvc
class AdminElectoralServiceApplicationTests {

    static final String SECRETO = "secreto-solo-para-pruebas-de-32-bytes";
    private static final SecretKey CLAVE =
            new SecretKeySpec(SECRETO.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

    @Autowired
    private MockMvc mvc;

    @Test
    void elEstadoEsPublico() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void sinTokenResponde401ConProblemDetails() throws Exception {
        mvc.perform(get("/api/v1/x"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("no-autenticado"))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    @Test
    void aceptaElTokenDeUnUsuario() throws Exception {
        pedir("/api/v1/x", token("electionsgt", "CIUDADANO")).andExpect(status().isNotFound());
    }

    @Test
    void unUsuarioNoPuedeHacersePasarPorServicio() throws Exception {
        pedir("/internal/x", token("electionsgt", "SERVICE")).andExpect(status().isUnauthorized());
    }

    @Test
    void lasRutasInternasSoloAceptanUnServicioAutorizado() throws Exception {
        pedir("/internal/x", token("padron-service", "SERVICE")).andExpect(status().isNotFound());
        pedir("/internal/x", token("otro-service", "SERVICE")).andExpect(status().isUnauthorized());
        pedir("/internal/x", token("electionsgt", "CIUDADANO")).andExpect(status().isForbidden());
    }

    @Test
    void lasRutasDeUsuarioRechazanLaCredencialDeServicio() throws Exception {
        pedir("/api/v1/x", token("padron-service", "SERVICE")).andExpect(status().isForbidden());
    }

    private ResultActions pedir(String ruta, String token) throws Exception {
        return mvc.perform(get(ruta).header("Authorization", "Bearer " + token));
    }

    private static String token(String emisor, String rol) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject("1")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(60))
                .claim("roles", List.of(rol))
                .build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(CLAVE))
                .encode(JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),
                        claims))
                .getTokenValue();
    }
}
