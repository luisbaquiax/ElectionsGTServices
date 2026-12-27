package com.luisbaquiax.votingservice.modules.voting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** El ciclo completo con los eventos de los otros servicios, por RabbitMQ. */
class EventosIT extends EntornoVotacion {

    private static final String COLA = "prueba.voting";
    private static final String PROGRAMADA = """
            {"eleccionId":1,"codigo":"EG-PRUEBA","nombre":"Elección",
             "limiteEmpadronamiento":"2026-01-01T00:00:00Z","inicioJornada":"%s",
             "cierreJornada":"%s",
             "candidaturas":[
                {"id":21,"cargo":"PRESIDENCIA","municipio":null,"nombre":"A","partido":"Partido A",
                 "siglas":"AAA","fotografiaId":3},
                {"id":23,"cargo":"ALCALDIA","municipio":"0101","nombre":"C","partido":"Partido A",
                 "siglas":"AAA","fotografiaId":3}],
             "municipios":[{"codigo":"0101","nombre":"Mixco","departamento":"01",
                 "nombreDepartamento":"Guatemala"}]}
            """;
    private static final String EMPADRONADA = """
            {"empadronamientoId":3,"eleccionId":1,"eleccion":"Elección","ciudadano":"%s",
             "municipio":"0101","mesaId":8,"mesa":"M-2","centro":"Escuela","direccion":"Zona 1",
             "registradoEn":"2026-01-01T00:00:00Z"}
            """.formatted(ANA);
    private static final String ABIERTA = "{\"eleccionId\":1,\"abiertaEn\":\"2026-01-01T00:00:00Z\"}";
    private static final String CERRADA = "{\"eleccionId\":1,\"cerradaEn\":\"2026-01-01T00:00:00Z\"}";

    @Autowired
    private RabbitTemplate rabbit;
    @Autowired
    private AmqpAdmin colas;

    @BeforeEach
    void vaciar() {
        jdbc.execute("""
                truncate voting.election_ref, voting.municipality_ref, voting.candidacy_ref,
                    voting.voter_ref cascade
                """);
        colas.declareQueue(new Queue(COLA, true));
        colas.declareBinding(new Binding(COLA, Binding.DestinationType.QUEUE,
                "electionsgt.eventos", "voting.#", null));
        colas.purgeQueue(COLA, false);
    }

    @Test
    void deLaProgramacionALosDefinitivos() throws Exception {
        // El padrón llega antes que la elección: vienen de servicios distintos.
        publicar("EmpadronamientoConfirmado", "padron.empadronamiento.confirmado", EMPADRONADA);
        esperar("voter_ref", 1);
        programar();
        esperar("election_ref", 1);
        consultar(ELECCION + "/papeleta", ciudadano(ANA)).andExpect(status().isOk())
                .andExpect(jsonPath("$.presidencia[0].candidaturaId").value(21))
                .andExpect(jsonPath("$.alcaldia[0].candidaturaId").value(23));
        error(votar(ANA, EN_BLANCO), 409, "eleccion-estado-no-permitido");

        publicar("EleccionAbierta", "adminelectoral.eleccion.abierta", ABIERTA);
        esperarEstado("ABIERTA");
        votar(ANA, voto(21, 23)).andExpect(status().isCreated());
        assertThat(contar("voting.outbox_event")).isZero();

        terminarJornada();
        error(votar(LUIS, EN_BLANCO), 403, "no-empadronado");
        UUID cierre = UUID.randomUUID();
        publicar(cierre, "EleccionCerrada", "adminelectoral.eleccion.cerrada", CERRADA);
        publicar(cierre, "EleccionCerrada", "adminelectoral.eleccion.cerrada", CERRADA);
        publicar("EleccionCerrada", "adminelectoral.eleccion.cerrada", CERRADA);
        esperar("processed_event", 5);
        assertThat(estadoDeLaEleccion()).isEqualTo("CERRADA");
        assertThat(contar("voting.result_publication")).isEqualTo(1);
        assertThat(jdbc.queryForObject("""
                select sum(votes) from voting.result_tally where scope_level = 'NACIONAL'
                """, Long.class)).isEqualTo(1);

        publicar("PRELIMINAR").andExpect(status().isCreated());
        publicar("DEFINITIVO").andExpect(status().isCreated());
        mockMvc.perform(get(ELECCION + "/resultados").accept(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value("DEFINITIVO"));
        Message evento = rabbit.receive(COLA, 10_000);
        assertThat(evento).isNotNull();
        assertThat(new String(evento.getBody(), StandardCharsets.UTF_8))
                .contains("ResultadosDefinitivosPublicados", "\"eleccionId\":1")
                .doesNotContain(ANA);
    }

    /** Abrir falla mientras no exista la elección, y se reintenta hasta que llega. */
    @Test
    void laAperturaEsperaALaEleccion() {
        publicar("EleccionAbierta", "adminelectoral.eleccion.abierta", ABIERTA);
        await().pollDelay(Duration.ofMillis(500)).until(() -> contar("voting.processed_event") == 0);
        // Se programa por SQL porque el consumidor de la cola está ocupado con el reintento.
        jdbc.update("""
                insert into voting.election_ref
                    (election_id, code, name, voting_start, voting_end)
                values (1, 'EG-PRUEBA', 'Elección', now(), now() + interval '1 hour')
                """);

        esperarEstado("ABIERTA");
    }

    private void programar() {
        publicar("EleccionProgramada", "adminelectoral.eleccion.programada", PROGRAMADA.formatted(
                Instant.now().minusSeconds(3600), Instant.now().plusSeconds(3600)));
    }

    private void publicar(String tipo, String llave, String datos) {
        publicar(UUID.randomUUID(), tipo, llave, datos);
    }

    private void publicar(UUID id, String tipo, String llave, String datos) {
        String sobre = """
                {"idEvento":"%s","tipoEvento":"%s","versionEvento":1,
                 "ocurridoEn":"2026-01-01T00:00:00Z","servicioProductor":"%s",
                 "idAgregado":"1","traceId":"traza-it","datos":%s}
                """.formatted(id, tipo, llave.substring(0, llave.indexOf('.')), datos);
        rabbit.send("electionsgt.eventos", llave, MessageBuilder
                .withBody(sobre.getBytes(StandardCharsets.UTF_8))
                .setContentType("application/json")
                .build());
    }

    private void esperar(String tabla, long filas) {
        await().atMost(Duration.ofSeconds(20)).until(() -> contar("voting." + tabla) == filas);
    }

    private void esperarEstado(String estado) {
        await().atMost(Duration.ofSeconds(20)).until(() -> estado.equals(estadoDeLaEleccion()));
    }
}
