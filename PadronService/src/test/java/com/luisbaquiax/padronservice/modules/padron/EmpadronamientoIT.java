package com.luisbaquiax.padronservice.modules.padron;

import com.luisbaquiax.padronservice.TestcontainersConfiguration;
import com.luisbaquiax.padronservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.padronservice.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.padronservice.modules.shared.internal.config.web.FiltroTraza;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * La SAGA completa con PostgreSQL y RabbitMQ reales. Un servidor HTTP sustituye a
 * AdminElectoralService: guarda los lugares reservados, para comprobar que se liberan.
 */
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("demo")
@SpringBootTest(properties = {
        "app.clientes.tiempo-respuesta=300ms",
        "app.reloj.configurable=true",
        "app.demo.cui-con-fallo=" + EmpadronamientoIT.CUI_CON_FALLO,
        "app.saga.intervalo=100ms",
        "app.saga.espera-inicial=300ms",
        "resilience4j.retry.instances.reservas.wait-duration=20ms",
        "resilience4j.circuitbreaker.instances.reservas.minimum-number-of-calls=5",
        "resilience4j.circuitbreaker.instances.reservas.wait-duration-in-open-state=60s"
})
@AutoConfigureMockMvc
class EmpadronamientoIT {

    static final String CUI_CON_FALLO = "9000000000101";
    private static final String CUI = "1000000000101";
    private static final String RUTA = "/api/v1/elecciones/EG-2027/empadronamiento";
    private static final String TRAZA = "5b0c1f0e-7f3a-4a0e-9c55-0d8f6a3b2c11";
    private static final String COLA = "prueba.padron";
    private static final RequestPostProcessor ADMIN = jwt()
            .jwt(token -> token.subject("2"))
            .authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR_ELECTORAL"));

    private static final Set<String> RESERVADAS = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger ESTADO_RESERVAR = new AtomicInteger();
    private static final AtomicInteger ESTADO_LIBERAR = new AtomicInteger();
    private static final AtomicLong DEMORA = new AtomicLong();
    private static final AtomicInteger LIBERACIONES = new AtomicInteger();
    private static final AtomicReference<String> CABECERAS = new AtomicReference<>();
    private static final HttpServer ADMIN_ELECTORAL = iniciarAdminElectoral();

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private RabbitTemplate rabbit;
    @Autowired
    private AmqpAdmin colas;
    @Autowired
    private CircuitBreakerRegistry circuitos;
    @MockitoBean
    private ICiudadanoLookup renap;

    @DynamicPropertySource
    static void servidores(DynamicPropertyRegistry registro) {
        registro.add(
                "spring.cloud.discovery.client.simple.instances.admin-electoral-service[0].uri",
                () -> "http://localhost:" + ADMIN_ELECTORAL.getAddress().getPort());
    }

    @BeforeEach
    void preparar() throws Exception {
        jdbc.execute("truncate padron.election_ref, padron.registration_saga,"
                + " padron.registration_saga_step, padron.voter_registration,"
                + " padron.outbox_event, padron.processed_event");
        RESERVADAS.clear();
        ESTADO_RESERVAR.set(200);
        ESTADO_LIBERAR.set(204);
        DEMORA.set(0);
        LIBERACIONES.set(0);
        circuitos.circuitBreaker("reservas").reset();
        colas.declareQueue(new Queue(COLA, true));
        colas.declareBinding(new Binding(COLA, Binding.DestinationType.QUEUE,
                "electionsgt.eventos", "padron.#", null));
        colas.purgeQueue(COLA, false);
        when(renap.buscarPorCui(any())).thenAnswer(llamada -> Optional.of(new CiudadanoResumen(
                llamada.getArgument(0), "Ana", "Pérez",
                LocalDate.of(1990, 1, 1), "01", "0101", true)));
        publicarEleccion(UUID.randomUUID());
        await().atMost(Duration.ofSeconds(20)).until(() -> contar("election_ref") == 1);
    }

    @AfterAll
    static void detener() {
        ADMIN_ELECTORAL.stop(0);
    }

    @Test
    void unEventoRepetidoNoTieneEfecto() {
        UUID id = UUID.randomUUID();
        publicarEleccion(id);
        publicarEleccion(id);
        publicarEleccion(UUID.randomUUID());

        // El de la preparación, el repetido y el último, que llega por la misma cola.
        await().atMost(Duration.ofSeconds(20)).until(() -> contar("processed_event") == 3);
        assertThat(contar("election_ref")).isEqualTo(1);
    }

    @Test
    void empadronaAsignaMesaYPublicaElEvento() throws Exception {
        empadronar(CUI)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mesa").value("M-2"))
                .andExpect(jsonPath("$.centro").value("C-1"));

        mvc.perform(get(RUTA).with(ciudadano(CUI)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCentro").value("Escuela Central"));
        empadronar(CUI)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("ya-empadronado"));
        ejecuciones("COMPLETADA")
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].ciudadano").value("*********0101"))
                .andExpect(jsonPath("$.contenido[0].pasos.length()").value(5));
        assertThat(RESERVADAS).hasSize(1);
        assertThat(CABECERAS.get()).startsWith("Bearer ey").endsWith(TRAZA);
        Message evento = rabbit.receive(COLA, 10_000);
        assertThat(evento).isNotNull();
        assertThat(new String(evento.getBody(), StandardCharsets.UTF_8))
                .contains("EmpadronamientoConfirmado", CUI, "\"municipio\":\"0101\"", TRAZA);
    }

    @Test
    void elAdministradorFiltraElPadron() throws Exception {
        empadronar(CUI).andExpect(status().isCreated());

        padron("").andExpect(jsonPath("$.contenido[0].cui").value(CUI));
        padron("?departamento=01&municipio=0101&centro=C-1&mesa=M-2")
                .andExpect(jsonPath("$.total").value(1));
        padron("?departamento=02").andExpect(jsonPath("$.total").value(0));
        padron("?municipio=0102").andExpect(jsonPath("$.total").value(0));
        padron("?centro=C-9").andExpect(jsonPath("$.total").value(0));
        padron("?mesa=M-9").andExpect(jsonPath("$.total").value(0));
        padron("?municipio=1").andExpect(status().isBadRequest());
    }

    @Test
    void sinCupoResponde409YNoCompensa() throws Exception {
        ESTADO_RESERVAR.set(409);

        empadronar(CUI)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("sin-cupo"));

        assertThat(estado(CUI)).isEqualTo("FALLIDA");
        assertThat(LIBERACIONES).hasValue(0);
        // Terminó, así que puede volver a intentarlo.
        ESTADO_RESERVAR.set(200);
        empadronar(CUI).andExpect(status().isCreated());
    }

    /** El lugar se reservó, pero la respuesta no llegó a tiempo. */
    @Test
    void siLaReservaNoRespondeATiempoResponde504YLiberaElLugar() throws Exception {
        DEMORA.set(600);

        empadronar(CUI)
                .andExpect(status().isGatewayTimeout())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("reserva-tiempo-agotado"));

        esperar(CUI, "COMPENSADA");
        sinRastro();
    }

    @Test
    void siFallaElPadronLiberaElLugarYNoQuedaNada() throws Exception {
        empadronar(CUI_CON_FALLO)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("fallo-de-demostracion"));

        assertThat(estado(CUI_CON_FALLO)).isEqualTo("COMPENSADA");
        assertThat(LIBERACIONES).hasValue(1);
        sinRastro();
        mvc.perform(get(RUTA + "/solicitudes").with(ciudadano(CUI_CON_FALLO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("COMPENSADA"))
                .andExpect(jsonPath("$[0].codigo").value("fallo-de-demostracion"));
        mvc.perform(get(RUTA + "/solicitudes").with(ciudadano(CUI)))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void repiteLaLiberacionHastaConfirmarla() throws Exception {
        ESTADO_LIBERAR.set(503);
        empadronar(CUI_CON_FALLO).andExpect(status().isServiceUnavailable());

        await().atMost(Duration.ofSeconds(20)).until(() -> LIBERACIONES.get() >= 3);
        assertThat(estado(CUI_CON_FALLO)).isEqualTo("COMPENSANDO");
        assertThat(RESERVADAS).hasSize(1);
        empadronar(CUI_CON_FALLO)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("empadronamiento-en-curso"));

        ESTADO_LIBERAR.set(204);
        esperar(CUI_CON_FALLO, "COMPENSADA");
        sinRastro();
    }

    @Test
    void retomaLasSagaInterrumpidas() {
        UUID reservando = interrumpida("2000000000101", "RESERVAR_LUGAR");
        interrumpida("3000000000101", "VALIDAR_RENAP");
        RESERVADAS.add(reservando.toString());

        esperar("2000000000101", "COMPENSADA");
        esperar("3000000000101", "FALLIDA");
        assertThat(LIBERACIONES).hasValue(1);
        assertThat(RESERVADAS).isEmpty();
    }

    @Test
    void variasSolicitudesDelMismoCiudadanoOcupanUnSoloLugar() throws Exception {
        List<Future<Integer>> respuestas = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(6)) {
            for (int i = 0; i < 12; i++)
                respuestas.add(hilos.submit(
                        () -> empadronar(CUI).andReturn().getResponse().getStatus()));
        }

        List<Integer> estados = new ArrayList<>();
        for (Future<Integer> respuesta : respuestas)
            estados.add(respuesta.get());
        assertThat(estados).containsOnly(201, 409).containsOnlyOnce(201);
        assertThat(contar("voter_registration")).isEqualTo(1);
        assertThat(RESERVADAS).hasSize(1);
    }

    @Test
    void conElCircuitoAbiertoResponde503SinLlamar() throws Exception {
        ESTADO_RESERVAR.set(503);
        empadronar("4000000000101")
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("reserva-no-disponible"));
        empadronar("5000000000101").andExpect(status().isServiceUnavailable());

        ESTADO_RESERVAR.set(200);
        empadronar(CUI)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("reservas-suspendidas"));
        assertThat(estado(CUI)).isEqualTo("FALLIDA");
        assertThat(RESERVADAS).isEmpty();
    }

    @Test
    void validaElPlazoConElRelojSimulado() throws Exception {
        try {
            mvc.perform(put("/api/v1/clock/padron").with(ADMIN)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"dateTime\": \"2027-05-01T00:00:00\"}"))
                    .andExpect(status().isOk());
            empadronar(CUI)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.codigo").value("plazo-vencido"));
        } finally {
            mvc.perform(post("/api/v1/clock/padron/reset").with(ADMIN)).andExpect(status().isOk());
        }
    }

    @Test
    void cadaRutaExigeSuRol() throws Exception {
        mvc.perform(post(RUTA)).andExpect(status().isUnauthorized());
        mvc.perform(post(RUTA).with(ADMIN)).andExpect(status().isForbidden());
        mvc.perform(get(RUTA + "/ejecuciones").with(ciudadano(CUI)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("acceso-denegado"));
        mvc.perform(get("/api/v1/elecciones/EG-2027/padron").with(ciudadano(CUI)))
                .andExpect(status().isForbidden());
        mvc.perform(get(RUTA).with(ciudadano(CUI)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("empadronamiento-no-encontrado"));
        mvc.perform(post("/api/v1/elecciones/OTRA/empadronamiento").with(ciudadano(CUI)))
                .andExpect(jsonPath("$.codigo").value("eleccion-no-encontrada"));
        ejecuciones("OTRO").andExpect(status().isBadRequest());
    }

    private void sinRastro() {
        assertThat(RESERVADAS).isEmpty();
        assertThat(contar("voter_registration")).isZero();
        assertThat(contar("outbox_event")).isZero();
    }

    private ResultActions empadronar(String cui) throws Exception {
        return mvc.perform(post(RUTA)
                .with(ciudadano(cui))
                .header(FiltroTraza.CABECERA, TRAZA));
    }

    private ResultActions ejecuciones(String estado) throws Exception {
        return mvc.perform(get(RUTA + "/ejecuciones?estado=" + estado).with(ADMIN));
    }

    private ResultActions padron(String filtros) throws Exception {
        return mvc.perform(get("/api/v1/elecciones/EG-2027/padron" + filtros).with(ADMIN));
    }

    private static RequestPostProcessor ciudadano(String cui) {
        return jwt()
                .jwt(token -> token.subject("7").claim("cui", cui))
                .authorities(new SimpleGrantedAuthority("ROLE_CIUDADANO"));
    }

    private void esperar(String cui, String estado) {
        await().atMost(Duration.ofSeconds(20)).until(() -> estado(cui).equals(estado));
    }

    private String estado(String cui) {
        return jdbc.queryForObject(
                "select status from padron.registration_saga where citizen_cui = ?",
                String.class, cui);
    }

    private int contar(String tabla) {
        return jdbc.queryForObject("select count(*) from padron." + tabla, Integer.class);
    }

    private UUID interrumpida(String cui, String paso) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                insert into padron.registration_saga
                    (id, election_id, citizen_cui, current_step, next_attempt_at)
                values (?, 1, ?, ?, now() - interval '1 second')
                """, id, cui, paso);
        return id;
    }

    private void publicarEleccion(UUID id) {
        String sobre = """
                {"idEvento": "%s", "tipoEvento": "EleccionProgramada", "versionEvento": 1,
                 "ocurridoEn": "2027-03-02T14:00:00Z", "servicioProductor": "adminelectoral",
                 "idAgregado": "1", "traceId": "traza-it", "datos": {
                    "eleccionId": 1, "codigo": "EG-2027", "nombre": "Elecciones 2027",
                    "limiteEmpadronamiento": "2027-05-01T06:00:00Z",
                    "inicioJornada": "2027-06-27T13:00:00Z",
                    "cierreJornada": "2027-06-28T00:00:00Z",
                    "candidaturas": [], "municipios": []}}
                """.formatted(id);
        rabbit.send("electionsgt.eventos", "adminelectoral.eleccion.programada", MessageBuilder
                .withBody(sobre.getBytes(StandardCharsets.UTF_8))
                .setContentType("application/json")
                .build());
    }

    private static HttpServer iniciarAdminElectoral() {
        try {
            HttpServer servidor = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            servidor.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            servidor.createContext("/internal/reservas/", EmpadronamientoIT::atender);
            servidor.start();
            return servidor;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static void atender(HttpExchange peticion) throws IOException {
        String saga = peticion.getRequestURI().getPath().substring("/internal/reservas/".length());
        if (peticion.getRequestMethod().equals("DELETE")) {
            LIBERACIONES.incrementAndGet();
            if (ESTADO_LIBERAR.get() == 204)
                RESERVADAS.remove(saga);
            peticion.sendResponseHeaders(ESTADO_LIBERAR.get(), -1);
            peticion.close();
            return;
        }
        CABECERAS.set(peticion.getRequestHeaders().getFirst("Authorization")
                + " " + peticion.getRequestHeaders().getFirst(FiltroTraza.CABECERA));
        int estado = ESTADO_RESERVAR.get();
        if (estado == 200)
            RESERVADAS.add(saga);
        byte[] cuerpo = (estado == 200
                ? """
                  {"mesaId": 8, "mesa": "M-2", "centro": "C-1",
                   "nombreCentro": "Escuela Central", "direccion": "Zona 1",
                   "reservadaEn": "2027-03-02T14:00:00Z"}
                  """
                : "{\"codigo\": \"sin-cupo\"}").getBytes(StandardCharsets.UTF_8);
        try {
            Thread.sleep(DEMORA.get());
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
        peticion.getResponseHeaders().set("Content-Type", "application/json");
        peticion.sendResponseHeaders(estado, cuerpo.length);
        peticion.getResponseBody().write(cuerpo);
        peticion.close();
    }
}
