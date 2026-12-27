package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.config.ConfiguracionRenap;
import com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.config.PropiedadesRenap;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Ejercita el adaptador contra un servidor HTTP local que imita el contrato de RENAP. */
class RenapCiudadanoAdapterTest {

    private static final Cui CUI = new Cui("2456789010901");
    private static final String CIUDADANO = """
            {"content":[{"cui":"2456789010901","firstNames":"Ana Lucía","lastNames":"Pérez",
            "birthDate":"1998-04-15","departmentCode":"09","municipalityCode":"0901",
            "enabled":true,"updatedAt":"2026-12-01T14:30:00Z"}],
            "page":0,"pageSize":1,"totalElements":1,"totalPages":1}
            """;

    private final AtomicInteger tokensEmitidos = new AtomicInteger();
    private final ExecutorService hilos = Executors.newVirtualThreadPerTaskExecutor();

    private HttpServer servidor;
    private RenapCiudadanoAdapter adaptador;

    private volatile int estadoToken = 200;
    private volatile int estado = 200;
    private volatile String cuerpo = CIUDADANO;
    private volatile long demoraToken;
    private volatile long demora;
    private volatile String metodo;
    private volatile String ruta;
    private volatile String autorizacion;
    private volatile String solicitud;

    @BeforeEach
    void iniciar() throws IOException {
        servidor = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        servidor.setExecutor(hilos);
        servidor.createContext("/oauth2/token", this::responderToken);
        servidor.createContext("/v1/citizens", this::responderCiudadanos);
        servidor.start();

        String url = "http://" + servidor.getAddress().getHostString()
                + ":" + servidor.getAddress().getPort();
        ConfiguracionRenap configuracion = new ConfiguracionRenap();
        adaptador = configuracion.renapCiudadanoAdapter(
                configuracion.renapCliente(new PropiedadesRenap(
                        url,
                        "cliente",
                        "secreto",
                        Duration.ofSeconds(1),
                        Duration.ofMillis(1500),
                        Duration.ofHours(1))));
    }

    @AfterEach
    void detener() {
        servidor.stop(0);
        hilos.shutdownNow();
    }

    @Test
    void devuelveAlCiudadanoSinPonerElCuiEnLaUrl() {
        assertThat(adaptador.buscarPorCui(CUI)).contains(new CiudadanoResumen(
                CUI, "Ana Lucía", "Pérez", LocalDate.of(1998, 4, 15), "09", "0901", true));

        assertThat(metodo).isEqualTo("QUERY");
        assertThat(ruta).isEqualTo("/v1/citizens");
        assertThat(solicitud).contains("\"cui\":\"2456789010901\"");
        assertThat(autorizacion).isEqualTo("Bearer token-1");
    }

    @Test
    void devuelveVacioSiElCiudadanoNoExiste() {
        cuerpo = "{\"content\":[]}";

        assertThat(adaptador.buscarPorCui(CUI)).isEmpty();
    }

    @Test
    void reutilizaElTokenAunConConsultasSimultaneas() throws Exception {
        List<Future<?>> consultas = new ArrayList<>();
        for (int i = 0; i < 10; i++)
            consultas.add(hilos.submit(() -> adaptador.buscarPorCui(CUI)));
        for (Future<?> consulta : consultas)
            consulta.get();

        assertThat(tokensEmitidos).hasValue(1);
    }

    @Test
    void pideOtroTokenDespuesDeUn401() {
        estado = 401;
        assertThatThrownBy(() -> adaptador.buscarPorCui(CUI))
                .isInstanceOf(ExternalServiceException.class);

        estado = 200;
        assertThat(adaptador.buscarPorCui(CUI)).isPresent();
        assertThat(autorizacion).isEqualTo("Bearer token-2");
    }

    @Test
    void conservaLaEsperaSugeridaPorRenap() {
        estado = 503;

        ExternalServiceException error = catchThrowableOfType(
                ExternalServiceException.class,
                () -> adaptador.buscarPorCui(CUI));

        assertThat(error.getCode()).isEqualTo("renap-no-disponible");
        assertThat(error.getRetryAfter()).contains(Duration.ofSeconds(7));
    }

    @Test
    void noConfundeCredencialesOAuthInvalidasConUnErrorDelUsuario() {
        estadoToken = 401;

        assertThatThrownBy(() -> adaptador.buscarPorCui(CUI))
                .isInstanceOf(ExternalServiceException.class)
                .extracting("code").isEqualTo("renap-no-disponible");
    }

    @Test
    void rechazaUnaRespuestaIncompleta() {
        cuerpo = "{\"content\":[{\"cui\":\"2456789010901\"}]}";

        assertThatThrownBy(() -> adaptador.buscarPorCui(CUI))
                .isInstanceOf(ExternalServiceException.class)
                .extracting("code").isEqualTo("renap-respuesta-invalida");
    }

    @Test
    void elLimiteDeTiempoCubreElTokenYLaConsultaJuntos() {
        // Ninguna de las dos llamadas supera por sí sola el límite de 1.5 s.
        demoraToken = 1000;
        demora = 1000;

        long inicio = System.nanoTime();
        assertThatThrownBy(() -> adaptador.buscarPorCui(CUI))
                .isInstanceOf(ExternalServiceTimeoutException.class);

        assertThat(Duration.ofNanos(System.nanoTime() - inicio))
                .isLessThan(Duration.ofMillis(1950));
    }

    private void responderToken(HttpExchange intercambio) throws IOException {
        esperar(demoraToken);
        String respuesta = estadoToken == 200
                ? "{\"access_token\":\"token-" + tokensEmitidos.incrementAndGet()
                        + "\",\"token_type\":\"Bearer\",\"expires_in\":900}"
                : "{\"error\":\"invalid_client\"}";
        responder(intercambio, estadoToken, respuesta);
    }

    private void responderCiudadanos(HttpExchange intercambio) throws IOException {
        metodo = intercambio.getRequestMethod();
        ruta = intercambio.getRequestURI().toString();
        autorizacion = intercambio.getRequestHeaders().getFirst("Authorization");
        solicitud = new String(
                intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        esperar(demora);
        if (estado == 503)
            intercambio.getResponseHeaders().set("Retry-After", "7");
        responder(intercambio, estado, estado == 200 ? cuerpo : "{\"status\":" + estado + "}");
    }

    private static void responder(
            HttpExchange intercambio,
            int estado,
            String cuerpo) throws IOException {

        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "application/json");
        intercambio.sendResponseHeaders(estado, bytes.length);
        intercambio.getResponseBody().write(bytes);
        intercambio.close();
    }

    private static void esperar(long milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
