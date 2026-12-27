package com.luisbaquiax.users.modules.users;

import com.luisbaquiax.users.TestcontainersConfiguration;
import com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application.ConsultarContactoQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Endpoint interno del que NotificationService obtiene el correo. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ContactoIT {

    private static final String CUI = "2456789010901";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private JwtEncoder jwtEncoder;

    @BeforeEach
    void preparar() {
        jdbc.update("delete from users.app_user where role = 'CIUDADANO'");
        jdbc.update("""
                insert into users.app_user (username, cui, email, password_hash, role)
                values (?, ?, 'ana@example.com', 'x', 'CIUDADANO')
                """, CUI, CUI);
    }

    @Test
    void notificacionesObtieneSoloElCorreo() throws Exception {
        consultar(CUI, token("notification-service", "SERVICE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", aMapWithSize(1)))
                .andExpect(jsonPath("$.correo").value("ana@example.com"));
    }

    @Test
    void sinCuentaResponde404YUnCuiInvalido400() throws Exception {
        String token = token("notification-service", "SERVICE");

        consultar("9999999999999", token)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("cuenta-no-encontrada"));
        consultar("123", token)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("validacion"));
    }

    @Test
    void rechazaAUsuariosYAOtrosServicios() throws Exception {
        consultar(CUI, token("electionsgt", "ADMINISTRADOR_ELECTORAL"))
                .andExpect(status().isForbidden());
        consultar(CUI, token("padron-service", "SERVICE")).andExpect(status().isUnauthorized());
        consultar(CUI, "no-es-un-token").andExpect(status().isUnauthorized());
    }

    @Test
    void losRecordsNoEscribenElCorreoEnLosLogs() {
        assertThat(new ConsultarContactoQuery(CUI).toString()).doesNotContain(CUI);
    }

    private ResultActions consultar(String cui, String token) throws Exception {
        return mockMvc.perform(post("/internal/cuentas/contacto")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content("{\"cui\": \"" + cui + "\"}"));
    }

    private String token(String emisor, String rol) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject(emisor)
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(60))
                .claim("roles", List.of(rol))
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }
}
