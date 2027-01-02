package com.luisbaquiax.adminelectoralservice.modules.shared.clock;

import com.luisbaquiax.adminelectoralservice.TokensPrueba;
import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "app.reloj.configurable=true")
@AutoConfigureMockMvc
class RelojIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private Clock reloj;

    @AfterEach
    void restablecer() throws Exception {
        mockMvc.perform(post("/api/v1/clock/reset").with(rol("ADMINISTRADOR_ELECTORAL")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulated").value(false));
    }

    @Test
    void simulaLaHoraQueRecibenLosCasosDeUso() throws Exception {
        simular("2027-06-27T07:00:00")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationTime").value(startsWith("2027-06-27T07:00:00")))
                .andExpect(jsonPath("$.simulated").value(true));

        assertThat(reloj.instant()).isCloseTo(
                Instant.parse("2027-06-27T13:00:00Z"),
                within(Duration.ofMinutes(1)));
    }

    @Test
    void losTokensConservanLaHoraReal() throws Exception {
        for (String fecha : List.of("2020-01-01T00:00:00", "2030-01-01T00:00:00")) {
            simular(fecha).andExpect(status().isOk());

            mockMvc.perform(get("/api/v1/clock")
                            .header("Authorization", "Bearer " + TokensPrueba.administrador()))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void rechazaFechasInvalidas() throws Exception {
        simular("2027-06-27T07:00:00Z").andExpect(status().isBadRequest());
        simular("mañana").andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/v1/clock")
                        .with(rol("ADMINISTRADOR_ELECTORAL"))
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("validacion"));
    }

    @Test
    void soloLoUsaElAdministrador() throws Exception {
        mockMvc.perform(get("/api/v1/clock")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/clock").with(rol("CIUDADANO")))
                .andExpect(status().isForbidden());
    }

    private ResultActions simular(String fecha) throws Exception {
        return mockMvc.perform(put("/api/v1/clock")
                .with(rol("ADMINISTRADOR_ELECTORAL"))
                .contentType(APPLICATION_JSON)
                .content("{\"dateTime\":\"%s\"}".formatted(fecha)));
    }

    private static JwtRequestPostProcessor rol(String rol) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }
}
