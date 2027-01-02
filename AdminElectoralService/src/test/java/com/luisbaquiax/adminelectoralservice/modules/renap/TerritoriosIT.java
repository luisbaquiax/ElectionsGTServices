package com.luisbaquiax.adminelectoralservice.modules.renap;

import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ElectionsException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.NotFoundException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TerritoriosIT {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ITerritorioLookup territorios;

    @Test
    void listaDepartamentosSinToken() throws Exception {
        when(territorios.listarDepartamentos())
                .thenReturn(List.of(new DepartamentoResumen("09", "Quetzaltenango")));

        mockMvc.perform(get("/api/v1/departamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("09"))
                .andExpect(jsonPath("$[0].nombre").value("Quetzaltenango"));
    }

    @Test
    void listaMunicipiosSinToken() throws Exception {
        when(territorios.listarMunicipios("09"))
                .thenReturn(List.of(new MunicipioResumen("0902", "Salcajá", "09")));

        mockMvc.perform(get("/api/v1/departamentos/09/municipios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("0902"))
                .andExpect(jsonPath("$[0].nombre").value("Salcajá"))
                .andExpect(jsonPath("$[0].codigoDepartamento").value("09"));
    }

    @Test
    void traduceLosErroresAProblemDetails() throws Exception {
        comprobarError(new ValidationException("codigo-territorial-invalido", "x"), 400);
        comprobarError(new NotFoundException("departamento-no-encontrado", "x"), 404);
        comprobarError(new ExternalServiceTimeoutException("renap-tiempo-agotado", "x", null), 504);
    }

    @Test
    void informaCuandoReintentarSiRenapNoEstaDisponible() throws Exception {
        when(territorios.listarDepartamentos()).thenThrow(new ExternalServiceException(
                "renap-no-disponible", "x", Duration.ofSeconds(7), null));

        mockMvc.perform(get("/api/v1/departamentos"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "7"))
                .andExpect(jsonPath("$.codigo").value("renap-no-disponible"));
    }

    @Test
    void soloAbreLasDosConsultas() throws Exception {
        mockMvc.perform(post("/api/v1/departamentos")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/departamentos/09")).andExpect(status().isUnauthorized());
    }

    private void comprobarError(
            ElectionsException error,
            int estado) throws Exception {

        // Una ruta distinta por caso: volver a programar la misma lanzaría el error anterior.
        when(territorios.listarMunicipios(String.valueOf(estado))).thenThrow(error);

        mockMvc.perform(get("/api/v1/departamentos/{codigo}/municipios", estado))
                .andExpect(status().is(estado))
                .andExpect(content().contentType(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value(error.getCode()));
    }
}
