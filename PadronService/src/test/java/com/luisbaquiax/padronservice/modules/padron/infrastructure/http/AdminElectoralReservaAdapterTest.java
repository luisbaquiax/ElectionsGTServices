package com.luisbaquiax.padronservice.modules.padron.infrastructure.http;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.DeadlineExpiredException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ElectionStateNotAllowedException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.NoCapacityException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationRejectedException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationTimeoutException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationUnavailableException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ReservationsSuspendedException;
import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.ResidenceWithoutCentersException;
import com.luisbaquiax.padronservice.modules.padron.domain.models.MesaReservada;
import com.sun.net.httpserver.HttpServer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.MESA;
import static com.luisbaquiax.padronservice.modules.padron.Ejemplos.SAGA_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Usa los registros reales de Resilience4j y un servidor HTTP local. */
class AdminElectoralReservaAdapterTest {

    private static final String CORRECTA = """
            {"mesaId": 8, "mesa": "M-2", "centro": "C-1", "nombreCentro": "Escuela Central",
             "direccion": "Zona 1", "reservadaEn": "2027-03-02T14:00:00Z"}
            """;

    private final Deque<Respuesta> respuestas = new ConcurrentLinkedDeque<>();
    private final AtomicInteger llamadas = new AtomicInteger();
    private final CircuitBreakerRegistry circuitos = CircuitBreakerRegistry.of(
            CircuitBreakerConfig.custom()
                    .slidingWindowSize(10)
                    .minimumNumberOfCalls(5)
                    .recordExceptions(
                            ResourceAccessException.class,
                            HttpServerErrorException.class)
                    .build());
    private final RetryRegistry reintentos = RetryRegistry.of(RetryConfig.custom()
            .maxAttempts(3)
            .waitDuration(Duration.ofMillis(5))
            .retryExceptions(
                    ResourceAccessException.class,
                    HttpServerErrorException.ServiceUnavailable.class)
            .build());

    private HttpServer servidor;
    private AdminElectoralReservaAdapter adaptador;

    private record Respuesta(int estado, String cuerpo, long demora) {
    }

    @BeforeEach
    void iniciar() throws IOException {
        servidor = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        servidor.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        servidor.createContext("/internal/reservas/" + SAGA_ID, peticion -> {
            llamadas.incrementAndGet();
            Respuesta respuesta = respuestas.size() > 1 ? respuestas.poll() : respuestas.peek();
            esperar(respuesta.demora());
            byte[] cuerpo = respuesta.cuerpo().getBytes(StandardCharsets.UTF_8);
            peticion.getResponseHeaders().set("Content-Type", "application/json");
            peticion.sendResponseHeaders(respuesta.estado(), cuerpo.length);
            peticion.getResponseBody().write(cuerpo);
            peticion.close();
        });
        servidor.start();
        adaptador = adaptador("http://localhost:" + servidor.getAddress().getPort());
    }

    @AfterEach
    void detener() {
        servidor.stop(0);
    }

    @Test
    void devuelveLaMesaReservada() {
        responder(200, CORRECTA);

        assertThat(reservar()).isEqualTo(MESA);
        assertThat(llamadas).hasValue(1);
    }

    @Test
    void repiteAnteUn503YSeRecupera() {
        responder(503, "{}");
        responder(503, "{}");
        responder(200, CORRECTA);

        assertThat(reservar()).isEqualTo(MESA);
        assertThat(llamadas).hasValue(3);
    }

    @Test
    void traduceLosRechazosSinReintentarNiContarlosEnElCircuito() {
        Map<String, Class<?>> casos = Map.of(
                "409 sin-cupo", NoCapacityException.class,
                "422 municipio-sin-centros", ResidenceWithoutCentersException.class,
                "409 plazo-vencido", DeadlineExpiredException.class,
                "409 eleccion-estado-no-permitido", ElectionStateNotAllowedException.class,
                "404 eleccion-no-encontrada", ElectionNotFoundException.class,
                "409 reserva-liberada", ReservationRejectedException.class,
                "403 acceso-denegado", ReservationRejectedException.class);
        for (Map.Entry<String, Class<?>> caso : casos.entrySet()) {
            String[] partes = caso.getKey().split(" ");
            respuestas.clear();
            responder(Integer.parseInt(partes[0]), "{\"codigo\": \"" + partes[1] + "\"}");

            assertThatThrownBy(this::reservar).isInstanceOf(caso.getValue());
        }
        assertThat(llamadas).hasValue(7);
        assertThat(circuito().getMetrics().getNumberOfFailedCalls()).isZero();
    }

    @Test
    void unRechazoSinCodigoLegibleTambienEsDefinitivo() {
        responder(400, "<html>");

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationRejectedException.class);
    }

    @Test
    void unError500CuentaPeroNoSeRepite() {
        responder(500, "{}");

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationUnavailableException.class);
        assertThat(llamadas).hasValue(1);
        assertThat(circuito().getMetrics().getNumberOfFailedCalls()).isEqualTo(1);
    }

    @Test
    void elTiempoAgotadoSeRepiteYResponde504() {
        respuestas.add(new Respuesta(200, CORRECTA, 1_000));

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationTimeoutException.class);
        assertThat(llamadas).hasValue(3);
    }

    /** El último intento no se envía, pero la causa fue el tiempo agotado. */
    @Test
    void siElCircuitoSeAbreEntreIntentosInformaElTiempoAgotado() {
        for (int i = 0; i < 4; i++)
            circuito().onError(0, TimeUnit.MILLISECONDS, new ResourceAccessException("sin red"));
        respuestas.add(new Respuesta(200, CORRECTA, 1_000));

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationTimeoutException.class);
        assertThat(llamadas).hasValue(1);
    }

    @Test
    void siUnIntentoQuedoSinRespuestaElRechazoPosteriorEsIncierto() {
        responder(503, "{}");
        responder(409, "{\"codigo\": \"sin-cupo\"}");

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationUnavailableException.class);
    }

    @Test
    void unaRespuestaIncompletaEsIncierta() {
        responder(200, "{\"mesaId\": 8}");

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationUnavailableException.class);
    }

    @Test
    void sinInstanciasEnEurekaCuentaComoConexionRechazada() {
        RestClient sinInstancias = RestClient.builder()
                .requestInterceptor((_, _, _) -> {
                    throw new IllegalStateException("No instances available");
                })
                .build();
        adaptador = new AdminElectoralReservaAdapter(sinInstancias, circuitos, reintentos);

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationUnavailableException.class);
        assertThat(circuito().getMetrics().getNumberOfFailedCalls()).isEqualTo(3);
    }

    @Test
    void elCircuitoSeAbreYDejaDeLlamar() {
        responder(503, "{}");
        assertThatThrownBy(this::reservar).isInstanceOf(ReservationUnavailableException.class);
        // El quinto fallo lo abre a mitad de esta: hubo intentos sin respuesta y hay que compensar.
        assertThatThrownBy(this::reservar).isInstanceOf(ReservationUnavailableException.class);
        assertThat(llamadas).hasValue(5);

        assertThatThrownBy(this::reservar).isInstanceOf(ReservationsSuspendedException.class);
        assertThat(llamadas).hasValue(5);
    }

    @Test
    void liberaConElCircuitoAbiertoEnUnSoloIntento() {
        circuito().transitionToOpenState();
        responder(204, "");
        adaptador.liberar(SAGA_ID);
        assertThat(llamadas).hasValue(1);

        respuestas.clear();
        responder(503, "{}");
        assertThatThrownBy(() -> adaptador.liberar(SAGA_ID))
                .isInstanceOf(HttpServerErrorException.class);
        assertThat(llamadas).hasValue(2);
    }

    private MesaReservada reservar() {
        return adaptador.reservar(SAGA_ID, 1L, "0101");
    }

    private void responder(int estado, String cuerpo) {
        respuestas.add(new Respuesta(estado, cuerpo, 0));
    }

    private CircuitBreaker circuito() {
        return circuitos.circuitBreaker("reservas");
    }

    /** Sustituye al balanceador: cambia el nombre lógico por la dirección del servidor local. */
    private AdminElectoralReservaAdapter adaptador(String destino) {
        JdkClientHttpRequestFactory conexiones = new JdkClientHttpRequestFactory();
        conexiones.setReadTimeout(Duration.ofMillis(300));
        RestClient cliente = RestClient.builder()
                .requestFactory((uri, metodo) -> conexiones.createRequest(
                        URI.create(destino + uri.getPath()), metodo))
                .build();
        return new AdminElectoralReservaAdapter(cliente, circuitos, reintentos);
    }

    private static void esperar(long milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }
}
