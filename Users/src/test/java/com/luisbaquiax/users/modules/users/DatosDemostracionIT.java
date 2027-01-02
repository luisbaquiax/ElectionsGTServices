package com.luisbaquiax.users.modules.users;

import com.luisbaquiax.users.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Comprueba las cuentas del perfil de datos de demostración. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes"
})
@AutoConfigureMockMvc
@ActiveProfiles("demo-datos")
class DatosDemostracionIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void cargaElPersonalYCincuentaCiudadanos() {
        assertThat(contar("users.app_user where role = 'CIUDADANO'")).isEqualTo(50);
        assertThat(contar("users.app_user where role <> 'CIUDADANO'")).isEqualTo(3);
        assertThat(contar("users.outbox_event")).isZero();
    }

    @ParameterizedTest
    @CsvSource({
            "admin, admin-demo-2027, ADMINISTRADOR_ELECTORAL",
            "revisor1, revisor-demo-2027, REVISOR_ELECTORAL",
            "revisor2, revisor-demo-2027, REVISOR_ELECTORAL",
            "2884964280101, ciudadano-demo-2027, CIUDADANO"
    })
    void lasCuentasPermitenIniciarSesion(String username, String clave, String rol)
            throws Exception {

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"username":"%s","contrasena":"%s"}
                                """.formatted(username, clave)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value(rol));
    }

    @Test
    void lasCuentasNuevasContinuanLosIds() {
        Long id = jdbcTemplate.queryForObject("""
                insert into users.app_user (username, cui, email, password_hash, role)
                values ('9999999999999', '9999999999999', 'x@example.com', 'x', 'CIUDADANO')
                returning id
                """, Long.class);
        jdbcTemplate.update("delete from users.app_user where id = ?", id);

        assertThat(id).isGreaterThan(53);
    }

    private int contar(String origen) {
        return jdbcTemplate.queryForObject("select count(*) from " + origen, Integer.class);
    }
}
