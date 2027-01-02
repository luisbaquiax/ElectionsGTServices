package com.luisbaquiax.adminelectoralservice.modules.adminelectoral;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.MessageBuilder;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.adminelectoralservice.TestcontainersConfiguration;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.MunicipioResumen;
import org.junit.jupiter.api.AfterEach;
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

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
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
class EleccionesIT {

    private static final String RUTA = "/api/v1/elecciones";
    private static final String UNA = RUTA + "/EG-PRUEBA";
    private static final String CALENDARIO = """
            {"limitePartidos":"2027-02-01T00:00:00",
             "limiteCandidaturas":"2027-03-01T00:00:00",
             "limiteEmpadronamiento":"2027-05-01T00:00:00",
             "inicioJornada":"2027-06-27T07:00:00",
             "cierreJornada":"2027-06-27T18:00:00"}""";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private RabbitTemplate mensajes;
    @MockitoBean
    private ITerritorioLookup territorios;

    @BeforeEach
    void preparar() throws Exception {
        DatosElectorales.limpiar(jdbc);
        when(territorios.listarDepartamentos()).thenReturn(List.of(
                new DepartamentoResumen("01", "Guatemala"),
                new DepartamentoResumen("09", "Quetzaltenango")));
        when(territorios.buscarMunicipio("0101"))
                .thenReturn(Optional.of(new MunicipioResumen("0101", "Guatemala", "01")));
        simular("2027-01-15T12:00:00");
    }

    @AfterEach
    void restablecerReloj() throws Exception {
        admin(post("/api/v1/clock/reset"), "").andExpect(status().isOk());
    }

    @Test
    void creaYConsultaSinToken() throws Exception {
        crear("EG-PRUEBA", CALENDARIO)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CONFIGURACION"))
                .andExpect(jsonPath("$.calendario.inicioJornada")
                        .value("2027-06-27T07:00:00-06:00"));

        mockMvc.perform(get(UNA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(0));
        mockMvc.perform(get(RUTA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.tamano").value(20))
                .andExpect(jsonPath("$.contenido[0].codigo").value("EG-PRUEBA"));
        mockMvc.perform(get(RUTA + "/OTRA"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("eleccion-no-encontrada"));
    }

    @Test
    void validaLasSolicitudes() throws Exception {
        crear("minúscula", CALENDARIO)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists());
        crear("E-1", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("validacion"));
        crear("E-1", CALENDARIO.replace("T18:00:00", "T06:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("calendario-invalido"));
        for (String desfase : List.of("Z", "-06:00"))
            crear("E-1", CALENDARIO.replace("T18:00:00", "T18:00:00" + desfase))
                    .andExpect(status().isBadRequest());
        for (String consulta : List.of("?tamano=101", "?tamano=0", "?pagina=-1", "?pagina=x"))
            mockMvc.perform(get(RUTA + consulta)).andExpect(status().isBadRequest());
    }

    @Test
    void soloElAdministradorEscribe() throws Exception {
        String transicion = "{\"estado\":\"PROGRAMADA\"}";

        mockMvc.perform(post(RUTA)).andExpect(status().isUnauthorized());
        mockMvc.perform(get(UNA + "/centros")).andExpect(status().isUnauthorized());
        for (String rol : List.of("CIUDADANO", "REVISOR_ELECTORAL"))
            mockMvc.perform(post(UNA + "/transiciones")
                            .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_" + rol)))
                            .contentType(APPLICATION_JSON)
                            .content(transicion))
                    .andExpect(status().isForbidden());
    }

    @Test
    void admiteUnaSolaEleccionSinPublicar() throws Exception {
        crear("EG-PRUEBA", CALENDARIO).andExpect(status().isCreated());
        crear("EG-PRUEBA", CALENDARIO)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("eleccion-codigo-repetido"));
        crear("E-2", CALENDARIO)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("eleccion-en-curso"));

        jdbc.update("update adminelectoral.election set status = 'PUBLICADA'");
        crear("E-2", CALENDARIO).andExpect(status().isCreated());
    }

    @Test
    void modificaConLaVersionConsultada() throws Exception {
        crear("EG-PRUEBA", CALENDARIO).andExpect(status().isCreated());

        modificar(0).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nuevo nombre"))
                .andExpect(jsonPath("$.version").value(1));
        modificar(0).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("modificacion-concurrente"));
    }

    @Test
    void recorreElFlujoHastaCerrarMoviendoElReloj() throws Exception {
        crear("EG-PRUEBA", CALENDARIO).andExpect(status().isCreated());
        rechaza("PROGRAMADA", 409, "transicion-fuera-de-fecha");
        rechaza("ABIERTA", 409, "transicion-no-permitida");
        rechaza("PUBLICADA", 409, "transicion-no-permitida");

        simular("2027-03-02T00:00:00");
        rechaza("PROGRAMADA", 422, "eleccion-incompleta");

        admin(post(UNA + "/centros"), """
                {"codigo":"C-1","nombre":"Centro","direccion":"Parque",
                 "departamento":"01","municipio":"0101"}""").andExpect(status().isCreated());
        admin(post(UNA + "/centros/C-1/mesas"), "{\"codigo\":\"M-1\",\"capacidad\":5}")
                .andExpect(status().isCreated());
        DatosElectorales.candidatura(jdbc, null, "APROBADO");
        DatosElectorales.candidatura(jdbc, "0101", "PENDIENTE");
        rechaza("PROGRAMADA", 422, "eleccion-incompleta");
        jdbc.update("update adminelectoral.candidacy set status = 'APROBADO'");
        avanza("PROGRAMADA");

        modificar(1).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("eleccion-estado-no-permitido"));
        rechaza("ABIERTA", 409, "transicion-fuera-de-fecha");

        simular("2027-06-27T07:00:00");
        avanza("ABIERTA");
        rechaza("CERRADA", 409, "transicion-fuera-de-fecha");

        simular("2027-06-27T18:00:00");
        avanza("CERRADA");
        rechaza("PUBLICADA", 409, "transicion-no-permitida");

        assertThat(jdbc.queryForList(
                "select event_type from shared.outbox_event order by created_at", String.class))
                .containsExactly("EleccionProgramada", "EleccionAbierta", "EleccionCerrada");
        assertThat(jdbc.queryForObject("""
                select payload::text from shared.outbox_event
                where event_type = 'EleccionProgramada'
                """, String.class)).contains("Candidato de prueba", "Guatemala", "PRESIDENCIA");
        publicarResultadosDosVeces();
    }

    /** VotingService publica los definitivos; el evento repetido no hace nada. */
    private void publicarResultadosDosVeces() throws Exception {
        long id = jdbc.queryForObject("select id from adminelectoral.election", Long.class);
        String mensaje = """
                {"idEvento":"%s","tipoEvento":"ResultadosDefinitivosPublicados",
                 "versionEvento":1,"ocurridoEn":"2027-06-28T02:00:00Z",
                 "servicioProductor":"voting","idAgregado":"%d","traceId":null,
                 "datos":{"eleccionId":%d,"publicadosEn":"2027-06-28T02:00:00Z"}}
                """.formatted(UUID.randomUUID(), id, id);
        for (int i = 0; i < 2; i++)
            mensajes.send("electionsgt.eventos", "voting.resultados.publicados",
                    MessageBuilder.withBody(mensaje.getBytes(StandardCharsets.UTF_8))
                            .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                            .build());

        for (int i = 0; i < 100 && !"PUBLICADA".equals(estado()); i++)
            Thread.sleep(100);
        assertThat(estado()).isEqualTo("PUBLICADA");
        assertThat(jdbc.queryForObject(
                "select count(*) from shared.processed_event", Long.class)).isEqualTo(1);
    }

    private String estado() {
        return jdbc.queryForObject(
                "select status from adminelectoral.election", String.class);
    }

    private void avanza(String estado) throws Exception {
        transicion(estado)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(estado));
    }

    private void rechaza(String estado, int http, String codigo) throws Exception {
        transicion(estado)
                .andExpect(status().is(http))
                .andExpect(jsonPath("$.codigo").value(codigo));
    }

    private ResultActions transicion(String estado) throws Exception {
        return admin(post(UNA + "/transiciones"), "{\"estado\":\"%s\"}".formatted(estado));
    }

    private ResultActions crear(String codigo, String calendario) throws Exception {
        return admin(post(RUTA), """
                {"codigo":"%s","nombre":"Elección","calendario":%s}
                """.formatted(codigo, calendario));
    }

    private ResultActions modificar(long version) throws Exception {
        return admin(put(UNA), """
                {"nombre":"Nuevo nombre","calendario":%s,"version":%d}
                """.formatted(CALENDARIO, version));
    }

    private void simular(String fecha) throws Exception {
        admin(put("/api/v1/clock"), "{\"dateTime\":\"%s\"}".formatted(fecha))
                .andExpect(status().isOk());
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
