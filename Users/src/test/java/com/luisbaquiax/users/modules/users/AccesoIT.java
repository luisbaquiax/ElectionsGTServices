package com.luisbaquiax.users.modules.users;

import com.jayway.jsonpath.JsonPath;
import com.luisbaquiax.electionsgt.eventos.mensajeria.publicacion.RegistroOutbox;
import com.luisbaquiax.users.TestcontainersConfiguration;
import com.luisbaquiax.users.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.users.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.users.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.users.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.users.modules.shared.Cui;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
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
class AccesoIT {

    private static final String CUI = "2456789010901";
    private static final String CLAVE = "clave-segura";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private JwtDecoder jwtDecoder;
    @Autowired
    private JwtEncoder jwtEncoder;
    @MockitoBean
    private ICiudadanoLookup ciudadanos;
    @MockitoSpyBean
    private RegistroOutbox outbox;
    @Autowired
    private AmqpAdmin rabbit;
    @Autowired
    private RabbitTemplate mensajes;

    @BeforeEach
    void preparar() {
        jdbcTemplate.update("delete from users.app_user where role = 'CIUDADANO'");
        jdbcTemplate.update("delete from users.outbox_event");
        when(ciudadanos.buscarPorCui(any())).thenReturn(Optional.of(ciudadano(true)));
    }

    @Test
    void registraYPermiteIniciarSesion() throws Exception {
        registrar(CUI, "ana@example.com", CLAVE)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(CUI))
                .andExpect(jsonPath("$.rol").value("CIUDADANO"))
                .andExpect(content().string(not(containsString(CLAVE))));

        String hash = jdbcTemplate.queryForObject(
                "select password_hash from users.app_user where cui = ?", String.class, CUI);
        assertThat(hash).startsWith("$2");

        Jwt jwt = jwtDecoder.decode(token(CUI, CLAVE));
        assertThat(jwt.getClaimAsString("cui")).isEqualTo(CUI);
        assertThat(jwt.getClaimAsStringList("roles")).containsExactly("CIUDADANO");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).hasHours(1);
    }

    @Test
    void rechazaUnSegundoRegistroDelMismoCui() throws Exception {
        registrar(CUI, "ana@example.com", CLAVE).andExpect(status().isCreated());

        registrar(CUI, "otra@example.com", CLAVE)
                .andExpect(status().isConflict())
                .andExpect(content().contentType(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("cuenta-ya-registrada"))
                .andExpect(jsonPath("$.instance").value("/api/v1/auth/registro"))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    @Test
    void creaUnaSolaCuentaAnteRegistrosSimultaneos() throws Exception {
        int solicitudes = 4;
        CyclicBarrier barrera = new CyclicBarrier(solicitudes);
        // Todas superan la comprobación previa y compiten al guardar.
        when(ciudadanos.buscarPorCui(any())).thenAnswer(llamada -> {
            barrera.await();
            return Optional.of(ciudadano(true));
        });

        List<Integer> estados = new ArrayList<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(solicitudes)) {
            List<Future<Integer>> respuestas = new ArrayList<>();
            for (int i = 0; i < solicitudes; i++)
                respuestas.add(hilos.submit(() -> registrar(CUI, "ana@example.com", CLAVE)
                        .andReturn().getResponse().getStatus()));
            for (Future<Integer> respuesta : respuestas)
                estados.add(respuesta.get());
        }

        assertThat(estados).containsExactlyInAnyOrder(201, 409, 409, 409);
        assertThat(cuentasDeCiudadanos()).isEqualTo(1);
        assertThat(eventosGuardados()).isEqualTo(1);
    }

    @Test
    void enviaCuentaRegistradaARabbit() throws Exception {
        Queue cola = new Queue("prueba.cuenta-registrada");
        rabbit.declareQueue(cola);
        rabbit.declareBinding(new Binding(
                cola.getName(),
                Binding.DestinationType.QUEUE,
                "electionsgt.eventos",
                "users.cuenta.registrada",
                null));

        registrar(CUI, "ana@example.com", CLAVE).andExpect(status().isCreated());

        Message mensaje = mensajes.receive(cola.getName(), 10_000);
        assertThat(mensaje).isNotNull();
        // El CUI y la contraseña no salen del servicio.
        assertThat(new String(mensaje.getBody(), StandardCharsets.UTF_8))
                .contains("CuentaRegistrada", "ana@example.com")
                .doesNotContain(CUI, CLAVE);
    }

    @Test
    void noGuardaLaCuentaSiNoSePuedeGuardarElEvento() throws Exception {
        doThrow(new IllegalStateException("fallo del outbox"))
                .when(outbox).registrar(any(), any(), any(), any());

        registrar(CUI, "ana@example.com", CLAVE)
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("error-interno"));

        assertThat(cuentasDeCiudadanos()).isZero();
    }

    @Test
    void informaLosCamposInvalidos() throws Exception {
        registrar("123", "no-es-correo", "corta")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("validacion"))
                .andExpect(jsonPath("$.errores.cui").isNotEmpty())
                .andExpect(jsonPath("$.errores.correo").isNotEmpty())
                .andExpect(jsonPath("$.errores.contrasena").isNotEmpty());
    }

    @Test
    void rechazaUnJsonIlegible() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro").contentType(APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("solicitud-invalida"));
    }

    @Test
    void rechazaAUnCiudadanoInhabilitado() throws Exception {
        when(ciudadanos.buscarPorCui(any())).thenReturn(Optional.of(ciudadano(false)));

        registrar(CUI, "ana@example.com", CLAVE)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value("ciudadano-inhabilitado"));
    }

    @Test
    void noDejaUnaCuentaParcialSiRenapFalla() throws Exception {
        when(ciudadanos.buscarPorCui(any())).thenThrow(new ExternalServiceException(
                "renap-no-disponible", "No disponible", Duration.ofSeconds(7), null));
        registrar(CUI, "ana@example.com", CLAVE)
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "7"))
                .andExpect(content().contentType(APPLICATION_PROBLEM_JSON));

        doThrow(new ExternalServiceTimeoutException("renap-tiempo-agotado", "Tarde", null))
                .when(ciudadanos).buscarPorCui(any());
        registrar(CUI, "ana@example.com", CLAVE)
                .andExpect(status().isGatewayTimeout());

        assertThat(cuentasDeCiudadanos()).isZero();
    }

    @Test
    void respondeIgualAUsuarioInexistenteYContrasenaIncorrecta() throws Exception {
        for (String usuario : List.of("admin", "no-existe"))
            login(usuario, "incorrecta")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.codigo").value("credenciales-invalidas"));
    }

    @Test
    void precargaAlPersonalSinCui() throws Exception {
        Jwt admin = jwtDecoder.decode(token("admin", "clave-admin-prueba"));
        Jwt revisor = jwtDecoder.decode(token("revisor1", "clave-revisor-prueba"));

        assertThat(admin.getClaimAsStringList("roles"))
                .containsExactly("ADMINISTRADOR_ELECTORAL");
        assertThat(revisor.getClaimAsStringList("roles")).containsExactly("REVISOR_ELECTORAL");
        assertThat(admin.hasClaim("cui")).isFalse();
    }

    @Test
    void unaRutaProtegidaAceptaSoloTokensPropiosYVigentes() throws Exception {
        Instant ahora = Instant.now();
        String valido = token("admin", "clave-admin-prueba");
        String deOtroEmisor = firmar("otro", ahora.plusSeconds(600));
        String vencido = firmar("electionsgt", ahora.minusSeconds(600));

        // Con identidad válida la ruta inexistente responde 404, no 401.
        consultarCon(valido).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("recurso-no-encontrado"));
        consultarCon(deOtroEmisor).andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("no-autenticado"));
        consultarCon(vencido).andExpect(status().isUnauthorized());
    }

    private ResultActions registrar(String cui, String correo, String clave) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/registro")
                .contentType(APPLICATION_JSON)
                .content("""
                        {"cui":"%s","correo":"%s","contrasena":"%s"}
                        """.formatted(cui, correo, clave)));
    }

    private ResultActions login(String username, String clave) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login")
                .contentType(APPLICATION_JSON)
                .content("""
                        {"username":"%s","contrasena":"%s"}
                        """.formatted(username, clave)));
    }

    private String token(String username, String clave) throws Exception {
        String respuesta = login(username, clave)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private ResultActions consultarCon(String token) throws Exception {
        return mockMvc.perform(get("/api/v1/no-existe").header("Authorization", "Bearer " + token));
    }

    private String firmar(String emisor, Instant expira) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject("1")
                .issuedAt(expira.minusSeconds(3600))
                .expiresAt(expira)
                .claim("roles", Collections.singletonList("ADMINISTRADOR_ELECTORAL"))
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }

    private int cuentasDeCiudadanos() {
        return jdbcTemplate.queryForObject(
                "select count(*) from users.app_user where role = 'CIUDADANO'", Integer.class);
    }

    private int eventosGuardados() {
        return jdbcTemplate.queryForObject(
                "select count(*) from users.outbox_event", Integer.class);
    }

    private static CiudadanoResumen ciudadano(boolean habilitado) {
        return new CiudadanoResumen(
                new Cui(CUI),
                "Ana",
                "Pérez",
                LocalDate.of(1998, 4, 15),
                "09",
                "0901",
                habilitado);
    }
}
