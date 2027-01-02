package com.luisbaquiax.adminelectoralservice.modules;

import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ArranqueIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creaLosEsquemasDeLosModulos() {
        List<String> esquemas = jdbcTemplate.queryForList(
                """
                        select schema_name
                        from information_schema.schemata
                        where schema_name in (
                            'shared', 'adminelectoral', 'files')
                        """,
                String.class);

        assertThat(esquemas).containsExactlyInAnyOrder(
                "shared", "adminelectoral", "files");
    }

    @Test
    void rechazaUnaRutaProtegidaSinToken() throws Exception {
        mockMvc.perform(get("/ruta-protegida"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
    }

    @Test
    void exponeHealthSinAutenticacion() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void noPermiteSimularLaHoraSiNoSeActiva() throws Exception {
        mockMvc.perform(get("/api/v1/clock")
                        .with(jwt().authorities(
                                new SimpleGrantedAuthority("ROLE_ADMINISTRADOR_ELECTORAL"))))
                .andExpect(status().isNotFound());
    }
}
