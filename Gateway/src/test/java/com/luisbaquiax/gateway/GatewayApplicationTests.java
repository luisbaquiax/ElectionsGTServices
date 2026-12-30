package com.luisbaquiax.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes"
})
@AutoConfigureMockMvc
class GatewayApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void elEstadoEsPublico() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void sinTokenResponde401ConProblemDetails() throws Exception {
        mvc.perform(get("/api/v1/notificaciones"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("no-autenticado"));
    }

    @Test
    void conUnTokenInvalidoResponde401() throws Exception {
        mvc.perform(get("/api/v1/notificaciones").header("Authorization", "Bearer no.es.valido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sinInstanciasDelServicioResponde503ConProblemDetails() throws Exception {
        mvc.perform(get("/api/v1/elecciones"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("servicio-no-disponible"));
    }

    @Test
    void unaRutaInexistenteOInternaResponde404ConProblemDetails() throws Exception {
        for (String ruta : List.of("/api/v1/ruta-protegida", "/internal/reservas/1"))
            mvc.perform(get(ruta).with(jwt()))
                    .andExpect(status().isNotFound())
                    .andExpect(content()
                            .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.codigo").value("recurso-no-encontrado"));
    }
}
