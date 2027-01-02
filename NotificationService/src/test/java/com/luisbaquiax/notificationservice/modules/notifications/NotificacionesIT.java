package com.luisbaquiax.notificationservice.modules.notifications;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import com.luisbaquiax.notificationservice.TestcontainersConfiguration;
import com.luisbaquiax.notificationservice.modules.notifications.usecases.enviarpendientes.application.EnviarPendientesUseCase;
import com.luisbaquiax.notificationservice.modules.shared.internal.config.web.FiltroTraza;
import com.sun.net.httpserver.HttpServer;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CORREO;
import static com.luisbaquiax.notificationservice.modules.notifications.Ejemplos.CUI;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Publica en RabbitMQ el JSON del catálogo de eventos y comprueba el correo que llega a un servidor
 * SMTP local. Un servidor HTTP sustituye a Users.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "app.seguridad.jwt.secreto=secreto-solo-para-pruebas-de-32-bytes",
        "app.clientes.espera-reintento=20ms",
        "app.notificaciones.intervalo=100ms",
        "app.notificaciones.maximo-intentos=3",
        "app.notificaciones.espera-inicial=200ms"
})
@AutoConfigureMockMvc
class NotificacionesIT {

    private static final RequestPostProcessor ADMIN = personal("ADMINISTRADOR_ELECTORAL");
    private static final RequestPostProcessor REVISOR = personal("REVISOR_ELECTORAL");
    private static final int PUERTO_SMTP = puertoLibre();
    private static final AtomicInteger ESTADO_USERS = new AtomicInteger();
    private static final AtomicInteger LLAMADAS_USERS = new AtomicInteger();
    private static final AtomicReference<String> CABECERAS_USERS = new AtomicReference<>();
    private static final HttpServer USERS = iniciarUsers();

    private static GreenMail smtp;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private RabbitTemplate rabbit;
    @Autowired
    private EnviarPendientesUseCase enviarPendientes;

    @DynamicPropertySource
    static void servidores(DynamicPropertyRegistry registro) {
        registro.add("spring.mail.host", () -> "127.0.0.1");
        registro.add("spring.mail.port", () -> PUERTO_SMTP);
        registro.add(
                "spring.cloud.discovery.client.simple.instances.users-service[0].uri",
                () -> "http://localhost:" + USERS.getAddress().getPort());
    }

    @BeforeEach
    void preparar() {
        jdbc.execute("truncate notifications.notification, notifications.processed_event");
        ESTADO_USERS.set(200);
        LLAMADAS_USERS.set(0);
        iniciarSmtp();
    }

    @AfterAll
    static void detener() {
        USERS.stop(0);
        detenerSmtp();
    }

    @Test
    void cuentaRegistradaUsaElCorreoDelEvento() throws Exception {
        publicar("users", "CuentaRegistrada", "users.cuenta.registrada", """
                {"usuarioId": 7, "correo": "ana@example.com",
                 "registradaEn": "2027-01-10T15:00:00Z"}
                """);

        assertThat(correoRecibido("Cuenta registrada")).contains("10/01/2027 09:00");
        assertThat(LLAMADAS_USERS).hasValue(0);
    }

    @Test
    void partidoEnviadoPideElCorreoAUsersConLaCredencialYLaTraza() throws Exception {
        publicar("adminelectoral", "PartidoEnviado", "adminelectoral.partido.enviado", """
                {"partidoId": 5, "nombre": "Alianza", "siglas": "ALI",
                 "representante": "1000000000101", "anterior": null,
                 "enviadoEn": "2027-01-15T18:00:00Z"}
                """);

        assertThat(correoRecibido("Solicitud de partido recibida")).contains("Alianza", "ALI");
        assertThat(CABECERAS_USERS.get()).startsWith("Bearer ey").endsWith("traza-it");
    }

    @Test
    void candidaturaEnviadaInformaCargoYMunicipio() throws Exception {
        publicar("adminelectoral", "CandidaturaEnviada", "adminelectoral.candidatura.enviada", """
                {"candidaturaId": 9, "nombre": "Ana Pérez", "cargo": "ALCALDIA",
                 "municipio": "0101", "representante": "1000000000101",
                 "anterior": "OBSERVADO", "enviadaEn": "2027-02-10T18:00:00Z"}
                """);

        assertThat(correoRecibido("Corrección de candidatura recibida"))
                .contains("Ana Pérez", "Alcaldía", "0101", "OBSERVADO");
    }

    @Test
    void revisionResueltaIncluyeElMotivo() throws Exception {
        publicar("adminelectoral", "RevisionResuelta", "adminelectoral.revision.resuelta",
                revision());

        assertThat(correoRecibido("Solicitud de partido: OBSERVADO"))
                .contains("Logotipo ilegible");
    }

    /** Lleva además los campos que solo usa VotingService: aquí se ignoran. */
    @Test
    void empadronamientoConfirmadoInformaCentroYMesa() throws Exception {
        publicar("padron", "EmpadronamientoConfirmado", "padron.empadronamiento.confirmado", """
                {"empadronamientoId": 3, "eleccionId": 1, "eleccion": "Elecciones 2027",
                 "ciudadano": "1000000000101", "municipio": "0101", "mesaId": 8, "mesa": "M-2",
                 "centro": "Escuela Central", "direccion": "Zona 1",
                 "registradoEn": "2027-03-01T18:00:00Z"}
                """);

        assertThat(correoRecibido("Empadronamiento confirmado"))
                .contains("Elecciones 2027", "Escuela Central", "Zona 1", "M-2");
    }

    @Test
    void unEventoRepetidoDejaUnSoloRegistroYUnSoloCorreo() {
        UUID id = UUID.randomUUID();
        for (int i = 0; i < 3; i++)
            publicar(id, "adminelectoral", "RevisionResuelta", "adminelectoral.revision.resuelta",
                    revision());
        // Llega por la misma cola, así que los anteriores ya se consumieron.
        publicar("adminelectoral", "RevisionResuelta", "adminelectoral.revision.resuelta",
                revision());

        await().atMost(Duration.ofSeconds(20)).until(() -> contar("ENVIADA") == 2);
        assertThat(total()).isEqualTo(2);
        assertThat(smtp.getReceivedMessages()).hasSize(2);
    }

    @Test
    void conElCorreoCaidoAgotaLosIntentosYSePuedeReintentar() throws Exception {
        detenerSmtp();
        publicar("adminelectoral", "RevisionResuelta", "adminelectoral.revision.resuelta",
                revision());

        esperar("FALLIDA");
        consultar("FALLIDA")
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].intentos").value(3))
                .andExpect(jsonPath("$.contenido[0].ultimoIntentoEn").isNotEmpty())
                .andExpect(jsonPath("$.contenido[0].proximoIntentoEn").isEmpty())
                .andExpect(jsonPath("$.contenido[0].ultimoError").isNotEmpty());

        iniciarSmtp();
        reintentar(idUnico())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
        esperar("ENVIADA");
        reintentar(idUnico())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("notificacion-no-reintentable"));
    }

    @Test
    void conUsersCaidoSiguePendienteYSeEnviaAlRecuperarse() throws Exception {
        ESTADO_USERS.set(503);
        publicar("adminelectoral", "RevisionResuelta", "adminelectoral.revision.resuelta",
                revision());

        // Más ciclos que el máximo de intentos: cada uno hace la llamada y dos reintentos.
        await().atMost(Duration.ofSeconds(20)).until(() -> LLAMADAS_USERS.get() >= 15);
        consultar("PENDIENTE")
                .andExpect(jsonPath("$.contenido[0].intentos").value(0))
                .andExpect(jsonPath("$.contenido[0].destinatario").isEmpty());

        ESTADO_USERS.set(200);
        esperar("ENVIADA");
        consultar("ENVIADA").andExpect(jsonPath("$.contenido[0].destinatario").value(CORREO));
    }

    @Test
    void sinCuentaQuedaFallidaTrasUnaSolaLlamada() {
        ESTADO_USERS.set(404);
        publicar("adminelectoral", "RevisionResuelta", "adminelectoral.revision.resuelta",
                revision());

        esperar("FALLIDA");
        assertThat(LLAMADAS_USERS).hasValue(1);
        assertThat(smtp.getReceivedMessages()).isEmpty();
    }

    @Test
    void variasInstanciasNoEnvianLaMisma() throws Exception {
        int cantidad = 30;
        for (int i = 0; i < cantidad; i++)
            jdbc.update("""
                    insert into notifications.notification
                        (event_id, recipient_email, procedure_type, reference_id,
                         procedure_status, subject, data)
                    values (?, ?, 'CUENTA', 1, 'REGISTRADO', 'Asunto', '{"fecha": "hoy"}')
                    """, UUID.randomUUID(), CORREO);

        try (ExecutorService hilos = Executors.newFixedThreadPool(3)) {
            for (int i = 0; i < 6; i++)
                hilos.submit(enviarPendientes::ejecutar);
        }

        await().atMost(Duration.ofSeconds(20)).until(() -> contar("ENVIADA") == cantidad);
        assertThat(smtp.getReceivedMessages()).hasSize(cantidad);
    }

    @Test
    void soloElAdministradorLasConsultaYReintenta() throws Exception {
        mockMvc.perform(get("/api/v1/notificaciones")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/notificaciones").with(REVISOR))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("acceso-denegado"));
        mockMvc.perform(post("/api/v1/notificaciones/1/reintentos").with(REVISOR))
                .andExpect(status().isForbidden());
        reintentar(999_999)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("notificacion-no-encontrada"));
        consultar("OTRO")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("validacion"));
    }

    private static String revision() {
        return """
                {"tramite": "PARTIDO", "solicitudId": 5, "nombre": "Alianza",
                 "representante": "1000000000101", "estado": "OBSERVADO",
                 "motivo": "Logotipo ilegible", "revisadaEn": "2027-01-16T18:00:00Z"}
                """;
    }

    private void publicar(String productor, String tipo, String llave, String datos) {
        publicar(UUID.randomUUID(), productor, tipo, llave, datos);
    }

    private void publicar(UUID id, String productor, String tipo, String llave, String datos) {
        String sobre = """
                {"idEvento": "%s", "tipoEvento": "%s", "versionEvento": 1,
                 "ocurridoEn": "2027-01-10T15:00:00Z", "servicioProductor": "%s",
                 "idAgregado": "1", "traceId": "traza-it", "datos": %s}
                """.formatted(id, tipo, productor, datos);
        rabbit.send("electionsgt.eventos", llave, MessageBuilder
                .withBody(sobre.getBytes(StandardCharsets.UTF_8))
                .setContentType("application/json")
                .build());
    }

    /** Espera el correo y devuelve su texto y su HTML, ya decodificados. */
    private String correoRecibido(String asunto) throws Exception {
        esperar("ENVIADA");
        MimeMessage[] correos = smtp.getReceivedMessages();
        assertThat(correos).hasSize(1);
        assertThat(correos[0].getSubject()).isEqualTo(asunto);
        assertThat(correos[0].getAllRecipients()[0]).hasToString(CORREO);
        return contenido(correos[0]);
    }

    private static String contenido(Part parte) throws Exception {
        if (!(parte.getContent() instanceof Multipart partes))
            return parte.getContent().toString();
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < partes.getCount(); i++)
            texto.append(contenido(partes.getBodyPart(i)));
        return texto.toString();
    }

    private void esperar(String estado) {
        await().atMost(Duration.ofSeconds(20)).until(() -> contar(estado) == 1);
    }

    private int contar(String estado) {
        return jdbc.queryForObject(
                "select count(*) from notifications.notification where send_status = ?",
                Integer.class, estado);
    }

    private int total() {
        return jdbc.queryForObject(
                "select count(*) from notifications.notification", Integer.class);
    }

    private long idUnico() {
        return jdbc.queryForObject("select id from notifications.notification", Long.class);
    }

    private ResultActions consultar(String estado) throws Exception {
        return mockMvc.perform(get("/api/v1/notificaciones?estado=" + estado).with(ADMIN));
    }

    private ResultActions reintentar(long id) throws Exception {
        return mockMvc.perform(
                post("/api/v1/notificaciones/" + id + "/reintentos").with(ADMIN));
    }

    private static RequestPostProcessor personal(String rol) {
        return jwt()
                .jwt(token -> token.subject("2"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    /** Responde el correo solo si el CUI llega en el cuerpo. */
    private static HttpServer iniciarUsers() {
        try {
            HttpServer servidor = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            servidor.createContext("/internal/cuentas/contacto", peticion -> {
                LLAMADAS_USERS.incrementAndGet();
                CABECERAS_USERS.set(peticion.getRequestHeaders().getFirst("Authorization")
                        + " " + peticion.getRequestHeaders().getFirst(FiltroTraza.CABECERA));
                String cuerpo = new String(
                        peticion.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                int estado = cuerpo.contains(CUI) ? ESTADO_USERS.get() : 400;
                byte[] respuesta = "{\"correo\": \"%s\"}".formatted(CORREO)
                        .getBytes(StandardCharsets.UTF_8);
                peticion.getResponseHeaders().set("Content-Type", "application/json");
                peticion.sendResponseHeaders(estado, respuesta.length);
                peticion.getResponseBody().write(respuesta);
                peticion.close();
            });
            servidor.start();
            return servidor;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static void iniciarSmtp() {
        detenerSmtp();
        smtp = new GreenMail(new ServerSetup(PUERTO_SMTP, "127.0.0.1", "smtp"));
        smtp.start();
    }

    private static void detenerSmtp() {
        if (smtp != null)
            smtp.stop();
        smtp = null;
    }

    private static int puertoLibre() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
