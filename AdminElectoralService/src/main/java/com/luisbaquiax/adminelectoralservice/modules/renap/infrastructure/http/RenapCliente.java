package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions.RenapInvalidResponseException;
import com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions.RenapTimeoutException;
import com.luisbaquiax.adminelectoralservice.modules.renap.domain.exceptions.RenapUnavailableException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceException;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;

/**
 * Envía consultas autenticadas a RENAP y traduce sus fallos a errores propios.
 */
@RequiredArgsConstructor
public class RenapCliente {

    private final RestClient cliente;
    private final RenapTokenProvider tokens;
    private final Duration tiempoTotal;

    /**
     * Limita el tiempo conjunto de obtener el token y consultar, no el de cada llamada.
     */
    public <T> T consultar(
            Function<RestClient, RestClient.RequestHeadersSpec<?>> solicitud,
            Class<T> tipo) {

        FutureTask<T> consulta = new FutureTask<>(() -> enviar(solicitud, tipo));
        Thread.ofVirtual().name("renap-consulta").start(consulta);
        try {
            return consulta.get(tiempoTotal.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException ex) {
            consulta.cancel(true);
            throw tiempoAgotado(ex);
        } catch (InterruptedException ex) {
            consulta.cancel(true);
            Thread.currentThread().interrupt();
            throw noDisponible(null, ex);
        } catch (ExecutionException ex) {
            throw traducir(ex.getCause());
        }
    }

    private <T> T enviar(
            Function<RestClient, RestClient.RequestHeadersSpec<?>> solicitud,
            Class<T> tipo) throws InterruptedException {

        String token = tokens.obtener();
        return solicitud.apply(cliente)
                .headers(cabeceras -> cabeceras.setBearerAuth(token))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(tipo);
    }

    private ExternalServiceException traducir(Throwable causa) {
        if (causa instanceof RestClientResponseException respuesta) {
            if (respuesta.getStatusCode().isSameCodeAs(HttpStatus.UNAUTHORIZED))
                tokens.descartar();
            return noDisponible(reintentarDespues(respuesta), causa);
        }
        for (Throwable actual = causa; actual != null; actual = actual.getCause()) {
            if (actual instanceof HttpTimeoutException)
                return tiempoAgotado(causa);
        }
        return noDisponible(null, causa);
    }

    private static Duration reintentarDespues(RestClientResponseException respuesta) {
        HttpHeaders cabeceras = respuesta.getResponseHeaders();
        String valor = cabeceras == null ? null : cabeceras.getFirst(HttpHeaders.RETRY_AFTER);
        return valor != null && valor.matches("\\d{1,6}")
                ? Duration.ofSeconds(Long.parseLong(valor))
                : null;
    }

    private static ExternalServiceException noDisponible(Duration espera, Throwable causa) {
        return new RenapUnavailableException(espera, causa);
    }

    static ExternalServiceException respuestaInvalida() {
        return new RenapInvalidResponseException();
    }

    private static ExternalServiceTimeoutException tiempoAgotado(Throwable causa) {
        return new RenapTimeoutException(causa);
    }
}
