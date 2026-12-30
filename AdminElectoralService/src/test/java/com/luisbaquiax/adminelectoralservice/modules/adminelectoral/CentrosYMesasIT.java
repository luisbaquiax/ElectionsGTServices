package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application.CrearEleccionUseCase;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class CentrosYMesasIT {

    private static final String CENTROS = "/api/v1/elecciones/EG-PRUEBA/centros";
    private static final String MESAS = CENTROS + "/C-1/mesas";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private CrearEleccionUseCase crearEleccion;
    @MockitoBean
    private ITerritorioLookup territorios;

    @BeforeEach
    void preparar() {
        DatosElectorales.limpiar(jdbc);
        when(territorios.listarDepartamentos()).thenReturn(List.of(
                new DepartamentoResumen("01", "Guatemala"),
                new DepartamentoResumen("09", "Quetzaltenango")));
        when(territorios.buscarMunicipio("0101"))
                .thenReturn(Optional.of(new MunicipioResumen("0101", "Guatemala", "01")));
        when(territorios.buscarMunicipio("0901"))
                .thenReturn(Optional.of(new MunicipioResumen("0901", "Quetzaltenango", "09")));
        crearEleccion.ejecutar(DatosElectorales.crearEleccion(DatosElectorales.CODIGO));
    }

    @Test
    void administraCentrosYMesasYSumaLaCapacidad() throws Exception {
        crearCentro("C-1", "01", "0101").andExpect(status().isCreated());
        crearCentro("C-2", "09", "0901").andExpect(status().isCreated());
        crearMesa("M-1", 10).andExpect(status().isCreated());
        crearMesa("M-2", 15).andExpect(status().isCreated());
        jdbc.update("update adminelectoral.polling_table set occupied = 4 where code = 'M-1'");

        admin(get(CENTROS + "?tamano=1"), "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.contenido.length()").value(1))
                .andExpect(jsonPath("$.contenido[0].mesas").value(2))
                .andExpect(jsonPath("$.contenido[0].capacidad").value(25))
                .andExpect(jsonPath("$.contenido[0].ocupados").value(4));
        admin(get(CENTROS + "?pagina=1&tamano=1"), "")
                .andExpect(jsonPath("$.contenido[0].codigo").value("C-2"))
                .andExpect(jsonPath("$.contenido[0].capacidad").value(0));
        admin(get(MESAS), "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].disponibles").value(6));

        admin(put(MESAS + "/M-2"), "{\"capacidad\":20}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacidad").value(20));
        admin(put(CENTROS + "/C-1"), centro("", "09", "0901"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.municipio").value("0901"))
                .andExpect(jsonPath("$.capacidad").value(30));

        admin(delete(MESAS + "/M-2"), "").andExpect(status().isNoContent());
        admin(delete(CENTROS + "/C-1"), "").andExpect(status().isNoContent());
        admin(get(MESAS), "").andExpect(status().isNotFound());
    }

    @Test
    void informaCodigosRepetidosYRecursosInexistentes() throws Exception {
        crearCentro("C-1", "01", "0101").andExpect(status().isCreated());
        crearMesa("M-1", 1).andExpect(status().isCreated());

        error(crearCentro("C-1", "01", "0101"), 409, "centro-codigo-repetido");
        error(crearMesa("M-1", 1), 409, "mesa-codigo-repetido");
        error(admin(delete(CENTROS + "/C-9"), ""), 404, "centro-no-encontrado");
        error(admin(delete(MESAS + "/M-9"), ""), 404, "mesa-no-encontrada");
        error(admin(get("/api/v1/elecciones/X/centros"), ""), 404, "eleccion-no-encontrada");
    }

    @Test
    void validaElMunicipioYLaCapacidad() throws Exception {
        error(crearCentro("C-1", "01", "0901"), 422, "municipio-invalido");
        error(crearCentro("C-1", "01", "0199"), 422, "municipio-invalido");
        error(crearCentro("C-1", "1", "0101"), 400, "validacion");
        crearCentro("C-1", "01", "0101").andExpect(status().isCreated());
        error(crearMesa("M-1", 0), 400, "validacion");
    }

    @Test
    void conservaUnCentroDondeHayCandidaturasActivas() throws Exception {
        crearCentro("C-1", "01", "0101").andExpect(status().isCreated());
        DatosElectorales.candidatura(jdbc, "0101", "OBSERVADO");

        error(admin(delete(CENTROS + "/C-1"), ""), 409, "centro-requerido");
        error(admin(put(CENTROS + "/C-1"), centro("", "09", "0901")), 409, "centro-requerido");

        jdbc.update("""
                insert into adminelectoral.review_history
                    (candidacy_id, previous_status, new_status, reason, actor_user_id)
                select id, 'OBSERVADO', 'RECHAZADO', 'x', 1 from adminelectoral.candidacy
                """);
        jdbc.update("update adminelectoral.candidacy set status = 'RECHAZADO'");
        admin(delete(CENTROS + "/C-1"), "").andExpect(status().isNoContent());
    }

    @Test
    void congelaLaEstructuraFueraDeConfiguracion() throws Exception {
        crearCentro("C-1", "01", "0101").andExpect(status().isCreated());
        crearMesa("M-1", 1).andExpect(status().isCreated());
        jdbc.update("update adminelectoral.election set status = 'PROGRAMADA'");
        String codigo = "eleccion-estado-no-permitido";

        error(crearCentro("C-2", "01", "0101"), 409, codigo);
        error(admin(put(CENTROS + "/C-1"), centro("", "01", "0101")), 409, codigo);
        error(admin(delete(CENTROS + "/C-1"), ""), 409, codigo);
        error(crearMesa("M-2", 1), 409, codigo);
        error(admin(put(MESAS + "/M-1"), "{\"capacidad\":2}"), 409, codigo);
        error(admin(delete(MESAS + "/M-1"), ""), 409, codigo);
        admin(get(CENTROS), "").andExpect(status().isOk());
    }

    private static void error(ResultActions respuesta, int http, String codigo) throws Exception {
        respuesta.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
    }

    private ResultActions crearCentro(
            String codigo,
            String departamento,
            String municipio) throws Exception {

        return admin(post(CENTROS), centro(
                "\"codigo\":\"" + codigo + "\",", departamento, municipio));
    }

    private static String centro(String codigo, String departamento, String municipio) {
        return """
                {%s"nombre":"Centro","direccion":"Parque",
                 "departamento":"%s","municipio":"%s"}
                """.formatted(codigo, departamento, municipio);
    }

    private ResultActions crearMesa(String codigo, int capacidad) throws Exception {
        return admin(post(MESAS), """
                {"codigo":"%s","capacidad":%d}
                """.formatted(codigo, capacidad));
    }

    private ResultActions admin(
            MockHttpServletRequestBuilder peticion,
            String cuerpo) throws Exception {

        return mockMvc.perform(peticion
                .with(jwt().authorities(
                        new SimpleGrantedAuthority("ROLE_ADMINISTRADOR_ELECTORAL")))
                .contentType(APPLICATION_JSON)
                .content(cuerpo));
    }
}
